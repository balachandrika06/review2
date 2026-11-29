package com.academiax.gateway.config;

import io.jsonwebtoken.*; import io.jsonwebtoken.security.Keys; import java.nio.charset.StandardCharsets;
import org.springframework.beans.factory.annotation.Value; import org.springframework.cloud.gateway.filter.GlobalFilter; import org.springframework.core.Ordered; import org.springframework.http.*; import org.springframework.stereotype.Component; import org.springframework.web.server.ServerWebExchange; import reactor.core.publisher.Mono;
@Component public class JwtIdentityFilter implements GlobalFilter, Ordered {
 private final JwtParser parser;
 public JwtIdentityFilter(@Value("${JWT_SECRET:change-this-to-a-long-random-secret-at-least-32-characters}") String secret){parser=Jwts.parser().verifyWith(Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8))).requireIssuer("academiax-auth").build();}
 @Override public Mono<Void> filter(ServerWebExchange exchange,org.springframework.cloud.gateway.filter.GatewayFilterChain chain){
  String path=exchange.getRequest().getURI().getPath(); HttpMethod method=exchange.getRequest().getMethod();
  boolean publicAuth=("/api/auth/login".equals(path)||"/api/auth/register".equals(path))&&HttpMethod.POST.equals(method);
  boolean publicCatalog=path.startsWith("/api/courses")&&HttpMethod.GET.equals(method);
  if(publicAuth||publicCatalog||HttpMethod.OPTIONS.equals(method))return chain.filter(exchange);
  String value=exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
  if(value==null||!value.startsWith("Bearer "))return reject(exchange,HttpStatus.UNAUTHORIZED);
  try{
   Claims claims=parser.parseSignedClaims(value.substring(7)).getPayload(); String role=String.valueOf(claims.get("role"));
   if(!authorized(path,method,role))return reject(exchange,HttpStatus.FORBIDDEN);
   var request=exchange.getRequest().mutate().headers(h->{h.remove("X-User-Email");h.set("X-User-Email",claims.getSubject());h.remove("X-User-Role");h.set("X-User-Role",role);h.remove("X-Internal-Service-Token");}).build();
   return chain.filter(exchange.mutate().request(request).build());
  }catch(JwtException|IllegalArgumentException e){return reject(exchange,HttpStatus.UNAUTHORIZED);}
 }
 private boolean authorized(String path,HttpMethod method,String role){
  if(path.startsWith("/api/auth/"))return "/api/auth/me".equals(path);
  if(path.startsWith("/api/courses"))return ((HttpMethod.POST.equals(method)||HttpMethod.PUT.equals(method))&&!path.matches(".*/(reserve|release)$")&&(role.equals("INSTRUCTOR")||role.equals("ADMIN"))) || (role.equals("ADMIN")&&HttpMethod.DELETE.equals(method));
  if(path.equals("/api/enrollments/waitlist"))return HttpMethod.GET.equals(method)&&(role.equals("INSTRUCTOR")||role.equals("ADMIN"));
  if(path.matches("/api/enrollments/[^/]+/priority"))return HttpMethod.PUT.equals(method)&&(role.equals("INSTRUCTOR")||role.equals("ADMIN"));
  if(path.matches("/api/enrollments/courses/[^/]+/allocate-next"))return HttpMethod.POST.equals(method)&&(role.equals("INSTRUCTOR")||role.equals("ADMIN"));
  if(path.startsWith("/api/enrollments"))return role.equals("STUDENT") || role.equals("ADMIN");
  if(path.startsWith("/api/payments"))return (role.equals("STUDENT")&&!path.endsWith("/all"))||(role.equals("ADMIN")&&path.endsWith("/all"));
  return false;
 }
 private Mono<Void> reject(ServerWebExchange e,HttpStatus status){e.getResponse().setStatusCode(status);return e.getResponse().setComplete();}
 @Override public int getOrder(){return -100;}
}
