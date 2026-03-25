package com.company.evote.security.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

@Component
public class JwtTokenProvider {

    // TODO: 프로덕션에서는 yml 환경변수(최소 256비트 이상 길이)로 관리해야 합니다.
    private final Key key = Keys.secretKeyFor(SignatureAlgorithm.HS256);

    // 24 hours
    private final long tokenValidityInMilliseconds = 1000L * 60 * 60 * 24;

    public String createToken(Long userId, String email, String role) {
        return createToken(userId, email, role, null, null);
    }

    // 이름/닉네임 포함 토큰 생성
    public String createToken(Long userId, String email, String role, String name, String nickname) {
        Date now = new Date();
        Date validity = new Date(now.getTime() + tokenValidityInMilliseconds);

        var builder = Jwts.builder()
                .setSubject(email)
                .claim("id", userId)
                .claim("role", role);
        if (name != null) builder.claim("name", name);
        if (nickname != null) builder.claim("nickname", nickname);
        builder.claim("email", email);
        return builder
                .setIssuedAt(now)
                .setExpiration(validity)
                .signWith(key)
                .compact();
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public Claims getClaims(String token) {
        return Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token).getBody();
    }
}
