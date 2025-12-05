// package Proyect.IoTParkers.iam.infrastructure.tokens;
//
// import org.springframework.stereotype.Component;
//
// import java.time.Instant;
// import java.util.Map;
// import java.util.concurrent.ConcurrentHashMap;
//
// /**
//  * InMemoryTokenBlocklist
//  *
//  * PROPÓSITO:
//  *  - Esta clase ofrece una implementación en memoria para mantener una "blocklist"
//  *    (lista de tokens denegados o revocados) sin necesidad de persistirla en BD.
//  *  - Es útil para prototipos, entornos de desarrollo o cuando no quieres depender
//  *    todavía de una tabla como `revoked_tokens` en la base de datos.
//  *
//  * CÓMO SE USARÍA (DISEÑO FUTURO):
//  *
//  * 1) Revocación de ACCESS TOKEN
//  *    - Cuando el usuario hace logout de un dispositivo, o quieres invalidar su access token
//  *      actual sin esperar a que expire:
//  *
//  *        inMemoryTokenBlocklist.blockAccess(jti, exp);
//  *
//  *    - En el filtro `BearerAuthorizationRequestFilter`, además de validar el JWT y revisar
//  *      la tabla `revoked_tokens`, podrías comprobar:
//  *
//  *        if (inMemoryTokenBlocklist.isAccessBlocked(jti)) {
//  *            // devolver 401 o 403
//  *        }
//  *
//  * 2) Revocación de REFRESH TOKEN
//  *    - De forma similar, cuando se haga logout o logout-all podrías registrar el `jti`
//  *      del refresh token en:
//  *
//  *        inMemoryTokenBlocklist.revokeRefresh(jti, exp);
//  *
//  *    - Y antes de aceptar un refresh token en el endpoint `/refresh`, comprobar:
//  *
//  *        if (inMemoryTokenBlocklist.isRefreshRevoked(jti)) {
//  *            // rechazar el refresh y obligar al usuario a volver a loguearse
//  *        }
//  *
//  * NOTA IMPORTANTE:
//  *  - Actualmente, el proyecto ya usa una solución robusta con persistencia en BD
//  *    (`RevokedToken`, `RevokedTokenRepository`, `TokenRevocationCommandService`).
//  *  - Por eso esta clase queda comentada como referencia de diseño alternativo
//  *    (in-memory) y no se utiliza en producción.
//  */
//
// // @Component
// // public class InMemoryTokenBlocklist {
//
// //     private final Map<String, Instant> accessDenylist = new ConcurrentHashMap<>();
// //     private final Map<String, Instant> revokedRefresh = new ConcurrentHashMap<>();
//
// //     public void blockAccess(String jti, Instant exp) {
// //         accessDenylist.put(jti, exp);
// //     }
//
// //     public boolean isAccessBlocked(String jti) {
// //         Instant exp = accessDenylist.get(jti);
// //         if (exp == null) return false;
// //         if (exp.isBefore(Instant.now())) {
// //             accessDenylist.remove(jti);
// //             return false;
// //         }
// //         return true;
// //     }
//
// //     public void revokeRefresh(String jti, Instant exp) {
// //         revokedRefresh.put(jti, exp);
// //     }
//
// //     public boolean isRefreshRevoked(String jti) {
// //         Instant exp = revokedRefresh.get(jti);
// //         if (exp == null) return false;
// //         if (exp.isBefore(Instant.now())) {
// //             revokedRefresh.remove(jti);
// //             return false;
// //         }
// //         return true;
// //     }
// // }
