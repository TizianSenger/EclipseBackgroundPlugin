package miku.background.actions;

import org.eclipse.jface.action.Action;
import org.eclipse.jface.preference.IPreferenceStore;

import miku.background.Activator;
import miku.background.preferences.PreferenceConstants;

public class ToggleBackgroundAction extends Action {

    public static final String ID = "miku.background.toggleAction";

    public ToggleBackgroundAction(String text) {
        setText(text);
        setId(ID);
        setToolTipText("Hintergrundbild ein/ausschalten");
        
        // Update checked state based on current preference
        IPreferenceStore store = Activator.getDefault().getPreferenceStore();
        setChecked(store.getBoolean(PreferenceConstants.P_ENABLED));
    }

    @Override
    public void run() {
        IPreferenceStore store = Activator.getDefault().getPreferenceStore();
        boolean currentState = store.getBoolean(PreferenceConstants.P_ENABLED);
        store.setValue(PreferenceConstants.P_ENABLED, !currentState);
        setChecked(!currentState);
    }
}
