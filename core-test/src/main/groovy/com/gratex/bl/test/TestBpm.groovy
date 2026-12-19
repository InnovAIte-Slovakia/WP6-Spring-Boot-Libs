package com.gratex.bl.test

import groovy.transform.CompileStatic
import io.restassured.response.Response
import org.junit.jupiter.api.Assertions

import java.util.stream.Collectors

/**
 * Do we need this?
 */
@CompileStatic
class TestBpm {

    enum CompleteActivityChecks {
        CheckActionPresent,
    }

    enum ButtonType {
        RED('red'),
        GREEN('green'),
        BLUE('blue'),
        GRAY('gray')

        private String value

        ButtonType(String value) {
            this.value = value
        }

        String getValue() {
            return value
        }
    }


    static Map getActiveProcess(String entityCode) {
        List<Map> processes = TestHttp.getRql('/bpm/process/', "and(eq(processEntityId,${entityCode}),eq(status,active))")
        assert processes.size() == 1

        return processes.first()
    }
    static Map getActiveActivity(String entityCode) {
        List<Map> activities = TestHttp.getRql('/bpm/activity/', "and(eq(entityId,${entityCode}),eq(status,active))")
        assert activities.size() == 1

        return activities.first()
    }
    static private List<Map>  getActionList(String activityCode) {
        Response actionsResponse = TestHttp.get("/bpm/activity/$activityCode/actions")
        assert actionsResponse.statusCode == 200

        return actionsResponse.body().as(List<Map>)
    }
    static Map completeActivityWithAction(String activityId, String actionCode) {
        Response response = TestHttp.post("/bpm/activity/$activityId/complete/$actionCode")
        assert response.statusCode() == 200

        return response.body().as(Map)
    }

    static void completeAction(String actionCode, int expectedStatusCode) {
        String activityId = TestContext.getAttribute('activityId')
        Response response = TestHttp.post("/bpm/activity/$activityId/complete/$actionCode")
        Assertions.assertEquals(expectedStatusCode, response.statusCode())

        def responseBody = response.body().as(Map)
        // donnt try to overwritte previous activity if none is provi
        if(responseBody.activityId) {
            TestContext.setAttribute('activityId', responseBody.activityId)
        } else {
            println("---------------- ${responseBody.message} ------------------------")
        }
    }

    static Map completeActivityOnEntityWithAction(String entityCode, String actionCode) {
        Map activity = getActiveActivity(entityCode)
        // printJson( activity)
        String activityCode = activity.get('code')

        def actions = getActionList(activityCode)
        assert actions.find(map -> map.get('code') == actionCode): """
Nenašla sa žiadna akcia v aktivite $activityCode.
K dispozǐcií sú akcie ${actions}.
"""
        if(actions.size() == 1)
            println("""
------------------------------------------------ HINT ------------------------------------------------
Pre aktivitu $activityCode sa nachádza práve jedna akcia.
Možno by si mohol zvážiť použiť funkciu 'completeButtonActivity', 
kde si akciu $actionCode nájde samo podľa farby tlačidla ${actions.first().get('buttonColor')}.
""")


        return completeActivityWithAction(activityCode, actionCode)
    }

    static Map completeActivityOnEntityWithButton(String entityCode, ButtonType buttonType) {
        Map activity = getActiveActivity(entityCode)
        String activityCode = activity.get('code')

        String color = buttonType.getValue()

        def actionsList = getActionList(activityCode)
        def actions = (List<String>) actionsList.stream()
                .filter(map -> map.get('buttonColor') == color)
                .map(map -> map.get('code') as String)
                .collect(Collectors.toList())

        assert actions.size() != 0: """
------------------------------------------------ POZOR ------------------------------------------------
Nenašla sa žiadna akcia v aktivite $activityCode pre tlačidlo farby $color.
Inými slovami, neexistuje tlačidlo s danou ($color) farbou pre túto aktivitu.
Možno si si zvolil nesprávnu farbu tlačidla alebo si zabudol splniť nejakú predošlú aktivity.
"""
        assert actions.size() == 1: """
------------------------------------------------ POZOR ------------------------------------------------
Našlo sa ${actions.size()} akcii v aktivite $activityCode pre $color farbu tlačidla.
Inými slovami, predpokladal si, že sa nachádza pre danú aktivitu tlačidlo jednej ($color) farby.
Ak sa nachádza pre danú aktivity viacero tlačidiel tejto farby, toto nie je správna funkcia.
Použi funkciu 'completeActivity', kde špecifikuješ, ktorú aktivitu z dostupných ${actions} cheš splniť.
"""
        def colorButtonCode = actions.first()
        println("----------------complete action $colorButtonCode ------------------------")
        return completeActivityWithAction(activityCode, colorButtonCode)
    }
}
