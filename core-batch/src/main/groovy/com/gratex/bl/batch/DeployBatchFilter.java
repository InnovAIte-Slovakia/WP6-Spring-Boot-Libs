package com.gratex.bl.batch;

import com.gratex.bl.utils.Pair;
import org.springframework.core.io.Resource;

public interface DeployBatchFilter {
    boolean test(Pair<String, Resource> stringResourcePair);
}
