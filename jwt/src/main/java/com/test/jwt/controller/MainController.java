package com.test.jwt.controller;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import com.test.jwt.auth.JWTUtil;
import com.test.jwt.dto.MemberDTO;
import com.test.jwt.entity.RefreshToken;
import com.test.jwt.repository.RefreshTokenRepository;
import com.test.jwt.service.MemberService;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class MainController {

    private final BCryptPasswordEncoder encoder;

	private final MemberService service;
	
	private final RefreshTokenRepository repo;
	private final JWTUtil jwtUtil;

	
	@GetMapping("/")
	public String index() {
		
		return "MainCountroller >>>>> /index";
	}
	
	@GetMapping("/member")
	public String member() {
		
		return "MainCountroller >>>>> /member";
	}
	@GetMapping(value="/member/info")
    public ResponseEntity<?> getMemberInfo() {
        
		//REST Server 응답 데이터
		//1. 문자열 or JSON
		//2. 1 + 상태코드(200,500,...)
		
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getPrincipal())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("인증되지 않은 사용자입니다.");
        }

        String username = authentication.getName();

        String role = authentication.getAuthorities().stream()
                            .findFirst()
                            .map(GrantedAuthority::getAuthority)
                            .orElse("UNKNOWN");

        Map<String, String> userInfo = new HashMap<>();
        userInfo.put("username", username);
        userInfo.put("role", role);
        
        //userInfo > JSON 생성
        //상태코드 > 200
        return ResponseEntity.ok(userInfo);
    }
	
	@GetMapping("/admin")
	public String admin() {
		
		return "MainCountroller >>>>> /admin";
	}
	
	@PostMapping("/joinok")
	public String joinok(MemberDTO dto) {
		
		System.out.println("memberdto >>>> "+ dto);
		
		service.join(dto);
		
		return "MainCountroller >>>>> /joinok";
	}
	
	@PostMapping("/logout")
	@Transactional
	public ResponseEntity<?> logout(@CookieValue(value = "refresh_cookie", required = false) String refreshToken, HttpServletResponse responese ) {
		
		if (refreshToken == null) {
								//401 에러
			return ResponseEntity.badRequest().body("Refresh token is missing");
		}
		
		try {
			
			//로그아웃  + 리프레시 토큰 > username > DB 삭제, 쿠키만료
			String username = jwtUtil.getUsername(refreshToken);
			
			repo.deleteByUsername(username);
			
			Cookie cookie = new Cookie("refresh_cookie", null);
			cookie.setMaxAge(0); //쿠키만료
			cookie.setPath("/");
			cookie.setHttpOnly(true);
			responese.addCookie(cookie);
			
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		
		return ResponseEntity.ok("logout successful");
		
		
	}
	
	@PostMapping("/reissue")
    public ResponseEntity<?> reissue(
            @CookieValue("refresh_cookie") String refreshToken,
            HttpServletResponse response) {

        try {

            String username = jwtUtil.getUsername(refreshToken);
            String role = jwtUtil.getRole(refreshToken);

            RefreshToken tokenEntity = repo.findByUsername(username);

            if (tokenEntity == null || !tokenEntity.getToken().equals(refreshToken)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid refresh token");
            }
            
            String newAccessToken = jwtUtil.createAccessToken(username, role);

            response.addHeader("Authorization", "Bearer " + newAccessToken);
            
            return ResponseEntity.ok("Token reissued");

        } catch (ExpiredJwtException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Refresh token expired");
        } catch (JwtException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid refresh token");
        }
    }
	
	
}
