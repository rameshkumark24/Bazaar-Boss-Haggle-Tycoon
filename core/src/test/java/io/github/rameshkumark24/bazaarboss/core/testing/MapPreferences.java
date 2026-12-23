package io.github.rameshkumark24.bazaarboss.core.testing;

import com.badlogic.gdx.Preferences;
import java.util.HashMap;
import java.util.Map;

/** libGDX's Preferences in memory: what's put is there only once it's flushed, as after a restart. */
public final class MapPreferences implements Preferences {

    private final Map<String, Object> saved;
    private final Map<String, Object> now;
    private int flushes;

    public MapPreferences() {
        this(new HashMap<>());
    }

    private MapPreferences(Map<String, Object> saved) {
        this.saved = saved;
        this.now = new HashMap<>(saved);
    }

    /** The same file, read by the next launch. */
    public MapPreferences afterARestart() {
        return new MapPreferences(saved);
    }

    public int flushes() {
        return flushes;
    }

    @Override
    public Preferences putBoolean(String key, boolean val) {
        return set(key, val);
    }

    @Override
    public Preferences putInteger(String key, int val) {
        return set(key, val);
    }

    @Override
    public Preferences putLong(String key, long val) {
        return set(key, val);
    }

    @Override
    public Preferences putFloat(String key, float val) {
        return set(key, val);
    }

    @Override
    public Preferences putString(String key, String val) {
        return set(key, val);
    }

    @Override
    public Preferences put(Map<String, ?> vals) {
        now.putAll(vals);
        return this;
    }

    @Override
    public boolean getBoolean(String key) {
        return getBoolean(key, false);
    }

    @Override
    public int getInteger(String key) {
        return getInteger(key, 0);
    }

    @Override
    public long getLong(String key) {
        return getLong(key, 0);
    }

    @Override
    public float getFloat(String key) {
        return getFloat(key, 0);
    }

    @Override
    public String getString(String key) {
        return getString(key, "");
    }

    @Override
    public boolean getBoolean(String key, boolean defValue) {
        return (Boolean) value(key, defValue);
    }

    @Override
    public int getInteger(String key, int defValue) {
        return (Integer) value(key, defValue);
    }

    @Override
    public long getLong(String key, long defValue) {
        return (Long) value(key, defValue);
    }

    @Override
    public float getFloat(String key, float defValue) {
        return (Float) value(key, defValue);
    }

    @Override
    public String getString(String key, String defValue) {
        return (String) value(key, defValue);
    }

    @Override
    public Map<String, ?> get() {
        return new HashMap<>(now);
    }

    @Override
    public boolean contains(String key) {
        return now.containsKey(key);
    }

    @Override
    public void clear() {
        now.clear();
    }

    @Override
    public void remove(String key) {
        now.remove(key);
    }

    @Override
    public void flush() {
        flushes++;
        saved.clear();
        saved.putAll(now);
    }

    private Preferences set(String key, Object value) {
        now.put(key, value);
        return this;
    }

    private Object value(String key, Object otherwise) {
        return now.containsKey(key) ? now.get(key) : otherwise;
    }
}
