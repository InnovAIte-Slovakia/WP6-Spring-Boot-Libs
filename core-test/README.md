# Testovacia knižnica

## Na čo je dobrá táto knižnica?
1. Posielanie autentifikovaných volaní voči službám aplikácie
   - podpora autentifikácie typu basic/openid/jwt 
2. Spúšťanie testov voči rozličným prostrediam
   - možnosť definovať si viaceré prostredia so špecifickými parametrami (a na jednom mieste v kóde)
   - pri spúštani testov si možno pomocou systémovej premennej nastaviť cieľové prostredie 
3. Možnosť jednoducho volať služby s rozličnými používateľmi a aplikáciami
   - možnosť vykonávať kód v kontexte špecifickej aplikácie a používateľa 
4. Možnosť uložiť si rôzne objekty a cookies v globalnom kontext
   - jeden globálny kontext (TestContext), ktorý možno refrencovať naprieč testami

## Moduly
1. com.gratex.bl.test.TestEnvironmentInfoProvider
   - definuje mapu prostredí, ich aplikácií, účtov, databázového pripojenia 
2. com.gratex.bl.test.TestContext
   - nutné inicializovať
   - drží si prihlasovacie údaje, cookies a mapu objektov
3. com.gratex.bl.test.TestHttp
   - obalené volania Get,Post o autentifikáciu com.gratex.bl.TestAuth.createAuthenfiticatedRequest
   - tiež užitočné volania getEntityMap, uploadDmsAtLocation, getRql (využivaju vnútorné Post/Get)
4. com.gratex.bl.test.TestAuth
   - obsahuje surové funkcie na získanie jwt/keycloak cookie/service tokenu
   - createAuthenfiticatedRequest automaticky z kontextu zvolí aplikáciu, uživateľa a formu autentifikácie

   
