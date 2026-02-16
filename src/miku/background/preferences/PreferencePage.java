package miku.background.preferences;

import org.eclipse.jface.preference.BooleanFieldEditor;
import org.eclipse.jface.preference.ComboFieldEditor;
import org.eclipse.jface.preference.FieldEditorPreferencePage;
import org.eclipse.jface.preference.FileFieldEditor;
import org.eclipse.jface.preference.IntegerFieldEditor;
import org.eclipse.ui.IWorkbench;
import org.eclipse.ui.IWorkbenchPreferencePage;

import miku.background.Activator;

public class PreferencePage extends FieldEditorPreferencePage implements IWorkbenchPreferencePage {

    public PreferencePage() {
        super(GRID);
        setPreferenceStore(Activator.getDefault().getPreferenceStore());
        setDescription("Konfiguriere den Hintergrund für deinen Eclipse Editor");
    }

    @Override
    public void createFieldEditors() {
        addField(new BooleanFieldEditor(
            PreferenceConstants.P_ENABLED,
            "&Hintergrundbild aktivieren",
            getFieldEditorParent()));

        FileFieldEditor fileEditor = new FileFieldEditor(
            PreferenceConstants.P_IMAGE_PATH,
            "&Bildpfad:",
            getFieldEditorParent());
        fileEditor.setFileExtensions(new String[] { "*.png;*.jpg;*.jpeg;*.gif", "*.png", "*.jpg;*.jpeg", "*.gif", "*.*" });
        addField(fileEditor);

        IntegerFieldEditor opacityEditor = new IntegerFieldEditor(
            PreferenceConstants.P_OPACITY,
            "&Transparenz (0-100):",
            getFieldEditorParent());
        opacityEditor.setValidRange(0, 100);
        addField(opacityEditor);
        
        addField(new ComboFieldEditor(
            PreferenceConstants.P_SCALE_MODE,
            "&Skalierungsmodus:",
            new String[][] {
                { "Einpassen (Fit)", PreferenceConstants.SCALE_MODE_FIT },
                { "Ausfüllen (Fill)", PreferenceConstants.SCALE_MODE_FILL },
                { "Strecken (Stretch)", PreferenceConstants.SCALE_MODE_STRETCH },
                { "Zentrieren (Center)", PreferenceConstants.SCALE_MODE_CENTER },
                { "Kacheln (Tile)", PreferenceConstants.SCALE_MODE_TILE }
            },
            getFieldEditorParent()));
    }

    @Override
    public void init(IWorkbench workbench) {
    }
}
