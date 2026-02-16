package miku.background.handlers;

import org.eclipse.core.commands.AbstractHandler;
import org.eclipse.core.commands.ExecutionEvent;
import org.eclipse.core.commands.ExecutionException;
import org.eclipse.jface.preference.IPreferenceStore;
import org.eclipse.ui.handlers.HandlerUtil;

import miku.background.Activator;
import miku.background.preferences.PreferenceConstants;

public class ToggleBackgroundHandler extends AbstractHandler {

    @Override
    public Object execute(ExecutionEvent event) throws ExecutionException {
        IPreferenceStore store = Activator.getDefault().getPreferenceStore();
        boolean currentState = store.getBoolean(PreferenceConstants.P_ENABLED);
        store.setValue(PreferenceConstants.P_ENABLED, !currentState);
        
        // Update toggle state
        HandlerUtil.toggleCommandState(event.getCommand());
        
        return null;
    }
}
