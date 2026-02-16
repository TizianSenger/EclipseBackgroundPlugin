package miku.background;

import java.io.File;
import java.io.FileInputStream;
import java.util.HashMap;
import java.util.Map;

import org.eclipse.jface.preference.IPreferenceStore;
import org.eclipse.jface.util.IPropertyChangeListener;
import org.eclipse.jface.util.PropertyChangeEvent;
import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.StyledText;
import org.eclipse.swt.graphics.GC;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.graphics.ImageData;
import org.eclipse.swt.graphics.ImageLoader;
import org.eclipse.swt.graphics.Rectangle;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Event;
import org.eclipse.swt.widgets.Listener;
import org.eclipse.ui.IEditorPart;
import org.eclipse.ui.IEditorReference;
import org.eclipse.ui.IPartListener2;
import org.eclipse.ui.IWorkbenchPage;
import org.eclipse.ui.IWorkbenchPartReference;
import org.eclipse.ui.IWorkbenchWindow;
import org.eclipse.ui.texteditor.ITextEditor;

import miku.background.preferences.PreferenceConstants;

public class BackgroundImagePainter implements IPropertyChangeListener, IPartListener2 {

    private Image backgroundImage;
    private IWorkbenchWindow window;
    private boolean enabled = false;
    private String imagePath = "";
    private int opacity = 50;
    private String scaleMode = PreferenceConstants.SCALE_MODE_FIT;
    private Map<StyledText, Image> cachedImagesMap = new HashMap<>();
    private Map<StyledText, Listener> resizeListenerMap = new HashMap<>();
    
    // GIF animation support
    private ImageData[] gifFrames = null;
    private int[] gifDelays = null;
    private int currentFrame = 0;
    private boolean isAnimatedGif = false;
    private Runnable animationRunnable = null;

    public void initialize(IWorkbenchWindow window) {
        this.window = window;
        
        IPreferenceStore store = Activator.getDefault().getPreferenceStore();
        store.addPropertyChangeListener(this);
        
        // Add part listener to track editor opening/closing
        window.getPartService().addPartListener(this);
        
        loadSettings();
        applyBackgroundToExistingEditors();
    }

    private void loadSettings() {
        IPreferenceStore store = Activator.getDefault().getPreferenceStore();
        enabled = store.getBoolean(PreferenceConstants.P_ENABLED);
        imagePath = store.getString(PreferenceConstants.P_IMAGE_PATH);
        opacity = store.getInt(PreferenceConstants.P_OPACITY);
        scaleMode = store.getString(PreferenceConstants.P_SCALE_MODE);
        
        if (enabled && imagePath != null && !imagePath.isEmpty()) {
            loadImage();
        }
    }

    private void loadImage() {
        // Stop any existing animation
        stopAnimation();
        
        if (backgroundImage != null && !backgroundImage.isDisposed()) {
            backgroundImage.dispose();
            backgroundImage = null;
        }
        
        gifFrames = null;
        gifDelays = null;
        currentFrame = 0;
        isAnimatedGif = false;

        try {
            File file = new File(imagePath);
            if (file.exists()) {
                Display display = Display.getDefault();
                
                // Try to load as animated GIF
                if (imagePath.toLowerCase().endsWith(".gif")) {
                    try {
                        ImageLoader loader = new ImageLoader();
                        FileInputStream fis = new FileInputStream(file);
                        gifFrames = loader.load(fis);
                        fis.close();
                        
                        if (gifFrames != null && gifFrames.length > 1) {
                            // It's an animated GIF
                            isAnimatedGif = true;
                            gifDelays = new int[gifFrames.length];
                            for (int i = 0; i < gifFrames.length; i++) {
                                gifDelays[i] = gifFrames[i].delayTime * 10; // Convert to milliseconds
                                if (gifDelays[i] == 0) {
                                    gifDelays[i] = 100; // Default delay if not specified
                                }
                            }
                            backgroundImage = new Image(display, gifFrames[0]);
                            startAnimation();
                        } else {
                            // Single frame GIF
                            backgroundImage = new Image(display, imagePath);
                        }
                    } catch (Exception e) {
                        // If gif loading fails, load as normal image
                        backgroundImage = new Image(display, imagePath);
                    }
                } else {
                    // Not a GIF, load normally
                    backgroundImage = new Image(display, imagePath);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void startAnimation() {
        if (!isAnimatedGif || gifFrames == null || gifDelays == null) {
            return;
        }
        
        final Display display = Display.getDefault();
        animationRunnable = new Runnable() {
            @Override
            public void run() {
                if (!enabled || gifFrames == null || display.isDisposed()) {
                    return;
                }
                
                // Move to next frame
                currentFrame = (currentFrame + 1) % gifFrames.length;
                
                // Update background image
                if (backgroundImage != null && !backgroundImage.isDisposed()) {
                    backgroundImage.dispose();
                }
                backgroundImage = new Image(display, gifFrames[currentFrame]);
                
                // Update all cached images
                updateAllCachedImages();
                
                // Schedule next frame
                if (isAnimatedGif && enabled) {
                    display.timerExec(gifDelays[currentFrame], this);
                }
            }
        };
        
        // Start the animation
        display.timerExec(gifDelays[0], animationRunnable);
    }
    
    private void stopAnimation() {
        if (animationRunnable != null) {
            Display display = Display.getDefault();
            if (display != null && !display.isDisposed()) {
                display.timerExec(-1, animationRunnable);
            }
            animationRunnable = null;
        }
    }
    
    private void updateAllCachedImages() {
        Display.getDefault().asyncExec(new Runnable() {
            @Override
            public void run() {
                for (StyledText styledText : cachedImagesMap.keySet().toArray(new StyledText[0])) {
                    if (styledText != null && !styledText.isDisposed()) {
                        Rectangle clientArea = styledText.getClientArea();
                        if (clientArea.width > 0 && clientArea.height > 0) {
                            // Remove old cached image
                            Image oldImage = cachedImagesMap.remove(styledText);
                            if (oldImage != null && !oldImage.isDisposed()) {
                                oldImage.dispose();
                            }
                            
                            // Create new cached image with current frame
                            Image newCachedImage = createScaledBackgroundImage(clientArea);
                            if (newCachedImage != null) {
                                cachedImagesMap.put(styledText, newCachedImage);
                                styledText.setBackgroundImage(newCachedImage);
                            }
                        }
                    }
                }
            }
        });
    }

    private void applyBackgroundToExistingEditors() {
        Display.getDefault().asyncExec(new Runnable() {
            @Override
            public void run() {
                IWorkbenchPage page = window.getActivePage();
                if (page != null) {
                    IEditorReference[] refs = page.getEditorReferences();
                    for (IEditorReference ref : refs) {
                        IEditorPart editor = ref.getEditor(false);
                        if (editor instanceof ITextEditor) {
                            applyBackgroundToEditor((ITextEditor) editor);
                        }
                    }
                }
            }
        });
    }

    private void applyBackgroundToEditor(ITextEditor editor) {
        if (editor == null) {
            return;
        }

        Display.getDefault().asyncExec(new Runnable() {
            @Override
            public void run() {
                try {
                    // Get the StyledText control from the editor
                    Control control = (Control) editor.getAdapter(Control.class);
                    if (control instanceof StyledText) {
                        StyledText styledText = (StyledText) control;
                        installPaintListener(styledText);
                    }
                } catch (Exception e) {
                    // Ignore if adapter is not available
                }
            }
        });
    }

    private void installPaintListener(final StyledText styledText) {
        if (styledText == null || styledText.isDisposed()) {
            return;
        }

        // Remove old cached image and listener if exists
        removeBackgroundFromControl(styledText);

        if (!enabled || backgroundImage == null || backgroundImage.isDisposed()) {
            return;
        }

        // Create and cache scaled background image for this control
        Rectangle clientArea = styledText.getClientArea();
        if (clientArea.width > 0 && clientArea.height > 0) {
            Image cachedImage = createScaledBackgroundImage(clientArea);
            if (cachedImage != null) {
                cachedImagesMap.put(styledText, cachedImage);
                styledText.setBackgroundImage(cachedImage);
                
                // Add resize listener to recreate image on resize
                Listener resizeListener = new Listener() {
                    @Override
                    public void handleEvent(Event event) {
                        if (enabled && backgroundImage != null && !backgroundImage.isDisposed()) {
                            // Recreate cached image on resize
                            removeBackgroundFromControl(styledText);
                            Rectangle newClientArea = styledText.getClientArea();
                            if (newClientArea.width > 0 && newClientArea.height > 0) {
                                Image newCachedImage = createScaledBackgroundImage(newClientArea);
                                if (newCachedImage != null) {
                                    cachedImagesMap.put(styledText, newCachedImage);
                                    styledText.setBackgroundImage(newCachedImage);
                                }
                            }
                        }
                    }
                };
                styledText.addListener(SWT.Resize, resizeListener);
                resizeListenerMap.put(styledText, resizeListener);
            }
        }
    }

    private Image createScaledBackgroundImage(Rectangle clientArea) {
        if (backgroundImage == null || backgroundImage.isDisposed()) {
            return null;
        }

        Display display = Display.getDefault();
        Rectangle imageBounds = backgroundImage.getBounds();
        
        // Create new image with transparency
        Image scaledImage = null;
        
        try {
            switch (scaleMode) {
                case PreferenceConstants.SCALE_MODE_FIT:
                    scaledImage = createScaledImage_Fit(display, imageBounds, clientArea);
                    break;
                    
                case PreferenceConstants.SCALE_MODE_FILL:
                    scaledImage = createScaledImage_Fill(display, imageBounds, clientArea);
                    break;
                    
                case PreferenceConstants.SCALE_MODE_STRETCH:
                    scaledImage = createScaledImage_Stretch(display, imageBounds, clientArea);
                    break;
                    
                case PreferenceConstants.SCALE_MODE_CENTER:
                    scaledImage = createScaledImage_Center(display, imageBounds, clientArea);
                    break;
                    
                case PreferenceConstants.SCALE_MODE_TILE:
                    scaledImage = createScaledImage_Tile(display, imageBounds, clientArea);
                    break;
                    
                default:
                    scaledImage = createScaledImage_Fit(display, imageBounds, clientArea);
                    break;
            }
            
            // Apply opacity
            if (scaledImage != null && opacity < 100) {
                Image transparentImage = applyOpacity(scaledImage, opacity);
                scaledImage.dispose();
                scaledImage = transparentImage;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return scaledImage;
    }

    private Image createScaledImage_Fit(Display display, Rectangle imageBounds, Rectangle clientArea) {
        double scaleX = (double) clientArea.width / imageBounds.width;
        double scaleY = (double) clientArea.height / imageBounds.height;
        double scale = Math.min(scaleX, scaleY);
        
        int scaledWidth = (int) (imageBounds.width * scale);
        int scaledHeight = (int) (imageBounds.height * scale);
        
        Image result = new Image(display, clientArea.width, clientArea.height);
        GC gc = new GC(result);
        
        int x = (clientArea.width - scaledWidth) / 2;
        int y = (clientArea.height - scaledHeight) / 2;
        
        gc.drawImage(backgroundImage, 
            0, 0, imageBounds.width, imageBounds.height,
            x, y, scaledWidth, scaledHeight);
        gc.dispose();
        
        return result;
    }

    private Image createScaledImage_Fill(Display display, Rectangle imageBounds, Rectangle clientArea) {
        double scaleX = (double) clientArea.width / imageBounds.width;
        double scaleY = (double) clientArea.height / imageBounds.height;
        double scale = Math.max(scaleX, scaleY);
        
        int scaledWidth = (int) (imageBounds.width * scale);
        int scaledHeight = (int) (imageBounds.height * scale);
        
        Image result = new Image(display, clientArea.width, clientArea.height);
        GC gc = new GC(result);
        
        int x = (clientArea.width - scaledWidth) / 2;
        int y = (clientArea.height - scaledHeight) / 2;
        
        gc.drawImage(backgroundImage, 
            0, 0, imageBounds.width, imageBounds.height,
            x, y, scaledWidth, scaledHeight);
        gc.dispose();
        
        return result;
    }

    private Image createScaledImage_Stretch(Display display, Rectangle imageBounds, Rectangle clientArea) {
        Image result = new Image(display, clientArea.width, clientArea.height);
        GC gc = new GC(result);
        
        gc.drawImage(backgroundImage, 
            0, 0, imageBounds.width, imageBounds.height,
            0, 0, clientArea.width, clientArea.height);
        gc.dispose();
        
        return result;
    }

    private Image createScaledImage_Center(Display display, Rectangle imageBounds, Rectangle clientArea) {
        Image result = new Image(display, clientArea.width, clientArea.height);
        GC gc = new GC(result);
        
        int x = (clientArea.width - imageBounds.width) / 2;
        int y = (clientArea.height - imageBounds.height) / 2;
        
        gc.drawImage(backgroundImage, x, y);
        gc.dispose();
        
        return result;
    }

    private Image createScaledImage_Tile(Display display, Rectangle imageBounds, Rectangle clientArea) {
        Image result = new Image(display, clientArea.width, clientArea.height);
        GC gc = new GC(result);
        
        int tileY = 0;
        while (tileY < clientArea.height) {
            int tileX = 0;
            while (tileX < clientArea.width) {
                gc.drawImage(backgroundImage, tileX, tileY);
                tileX += imageBounds.width;
            }
            tileY += imageBounds.height;
        }
        gc.dispose();
        
        return result;
    }

    private Image applyOpacity(Image image, int opacity) {
        ImageData imageData = image.getImageData();
        
        // Apply alpha to all pixels
        int alphaValue = (int) (255 * (opacity / 100.0));
        
        if (imageData.alphaData == null) {
            imageData.alphaData = new byte[imageData.width * imageData.height];
        }
        
        for (int i = 0; i < imageData.alphaData.length; i++) {
            int currentAlpha = imageData.alphaData[i] & 0xFF;
            if (currentAlpha == 0) {
                imageData.alphaData[i] = (byte) alphaValue;
            } else {
                imageData.alphaData[i] = (byte) ((currentAlpha * alphaValue) / 255);
            }
        }
        
        return new Image(Display.getDefault(), imageData);
    }

    private void removeBackgroundFromControl(StyledText styledText) {
        if (styledText == null || styledText.isDisposed()) {
            return;
        }
        
        // Remove cached image
        Image cachedImage = cachedImagesMap.remove(styledText);
        if (cachedImage != null && !cachedImage.isDisposed()) {
            cachedImage.dispose();
        }
        
        // Remove resize listener
        Listener resizeListener = resizeListenerMap.remove(styledText);
        if (resizeListener != null) {
            styledText.removeListener(SWT.Resize, resizeListener);
        }
        
        // Clear background image
        if (!styledText.isDisposed()) {
            styledText.setBackgroundImage(null);
        }
    }

    private void removeAllBackgrounds() {
        Display.getDefault().asyncExec(new Runnable() {
            @Override
            public void run() {
                for (StyledText styledText : cachedImagesMap.keySet().toArray(new StyledText[0])) {
                    removeBackgroundFromControl(styledText);
                }
            }
        });
    }

    public void dispose() {
        stopAnimation();
        
        IPreferenceStore store = Activator.getDefault().getPreferenceStore();
        store.removePropertyChangeListener(this);
        
        if (window != null) {
            window.getPartService().removePartListener(this);
        }
        
        removeAllBackgrounds();
        
        if (backgroundImage != null && !backgroundImage.isDisposed()) {
            backgroundImage.dispose();
        }
    }

    @Override
    public void propertyChange(PropertyChangeEvent event) {
        String property = event.getProperty();
        
        if (PreferenceConstants.P_ENABLED.equals(property) ||
            PreferenceConstants.P_IMAGE_PATH.equals(property) ||
            PreferenceConstants.P_OPACITY.equals(property) ||
            PreferenceConstants.P_SCALE_MODE.equals(property)) {
            
            loadSettings();
            applyBackgroundToExistingEditors();
        }
    }

    // IPartListener2 methods - track when editors open/close
    @Override
    public void partOpened(IWorkbenchPartReference partRef) {
        if (partRef.getPart(false) instanceof ITextEditor) {
            applyBackgroundToEditor((ITextEditor) partRef.getPart(false));
        }
    }

    @Override
    public void partClosed(IWorkbenchPartReference partRef) {
        // Cleanup happens automatically when control is disposed
    }

    @Override
    public void partActivated(IWorkbenchPartReference partRef) {
        // Not needed
    }

    @Override
    public void partBroughtToTop(IWorkbenchPartReference partRef) {
        // Not needed
    }

    @Override
    public void partDeactivated(IWorkbenchPartReference partRef) {
        // Not needed
    }

    @Override
    public void partHidden(IWorkbenchPartReference partRef) {
        // Not needed
    }

    @Override
    public void partVisible(IWorkbenchPartReference partRef) {
        // Not needed
    }

    @Override
    public void partInputChanged(IWorkbenchPartReference partRef) {
        // Not needed
    }
}