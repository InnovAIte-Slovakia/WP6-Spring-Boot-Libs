// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.meta;

/** Companion that fails on construction, to pin error propagation. */
public class MetaCompilerFixtures_ExplodingPrecompiled_meta extends MetaCompilerFixtures.NoopMeta {

    public MetaCompilerFixtures_ExplodingPrecompiled_meta() {
        throw new IllegalStateException("boom");
    }
}
