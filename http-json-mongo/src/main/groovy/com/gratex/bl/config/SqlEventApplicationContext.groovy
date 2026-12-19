package com.gratex.bl.config

import static com.gratex.bl.config.RestMongoConfigDsl.ref

class SqlEventApplicationContext {
    def static config(args = null) {
        def eventModel = ref('eventModel')
        [
                sqlEvent: [
                        repository: [
                                collection: 'sql.event',
                                model     : [bean: eventModel]
                        ]
                ]
        ]
    }
}
