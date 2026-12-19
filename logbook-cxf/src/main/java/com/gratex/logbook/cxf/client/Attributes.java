package com.gratex.logbook.cxf.client;

import lombok.experimental.UtilityClass;

@UtilityClass
final class Attributes {

    static final String REQUEST_WRITING_STAGE = Attributes.class.getName() + ".REQUEST.WRITING.STAGE";
    static final String RESPONSE_PROCESSING_STAGE = Attributes.class.getName() + ".RESPONSE.PROCESSING.STAGE";

}
