package miku.background.preferences;

import org.eclipse.core.runtime.preferences.AbstractPreferenceInitializer;
import org.eclipse.jface.preference.IPreferenceStore;

import miku.background.Activator;

public class PreferenceInitializer extends AbstractPreferenceInitializer {

    @Override
    public void initializeDefaultPreferences() {
        IPreferenceStore store = Activator.getDefault().getPreferenceStore();
        store.setDefault(PreferenceConstants.P_ENABLED, false);
        store.setDefault(PreferenceConstants.P_IMAGE_PATH, "");
        store.setDefault(PreferenceConstants.P_OPACITY, 50);
        store.setDefault(PreferenceConstants.P_SCALE_MODE, PreferenceConstants.SCALE_MODE_FIT);
    }
}
