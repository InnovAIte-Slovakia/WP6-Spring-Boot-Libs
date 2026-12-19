package com.gratex.bl.buildinfo;

import java.util.Map;
import java.util.Set;

public interface RollingListener {

    public void onVersion(String version, Set<String> up, Map<String, String> versions);

}
