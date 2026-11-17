package com.as.simplewallet.security;

import com.as.simplewallet.enums.UserStatusEnums;
import com.as.simplewallet.repository.BlacklistedTokenRepository;
import com.as.simplewallet.repository.UserRepository;
import com.as.simplewallet.service.PermissionService;
import com.as.simplewallet.util.HashUtil;
import com.as.simplewallet.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    // set when the token belongs to a user who logged out, so the entry point can answer AUT005
    public static final String LOGGED_OUT_ATTRIBUTE = "tokenLoggedOut";

    private static final String AUTH_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    private final BlacklistedTokenRepository blacklistedTokenRepository;
    private final PermissionService permissionService;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {

        String authHeader = request.getHeader(AUTH_HEADER);

        if (authHeader != null && authHeader.startsWith(BEARER_PREFIX)) {
            String token = authHeader.substring(BEARER_PREFIX.length());

            if (jwtUtil.isTokenValid(token)) {
                if (blacklistedTokenRepository.existsByTokenHash(HashUtil.sha256(token))) {
                    request.setAttribute(LOGGED_OUT_ATTRIBUTE, true);
                } else {
                    String mobileNumber = jwtUtil.extractSubject(token);

                    // A blocked user, or a user who must still change the temporary password
                    // (for example after an admin reset), is not let in even with a valid token.
                    userRepository.findByMobileNumber(mobileNumber)
                            .filter(user -> user.getStatus() == UserStatusEnums.ACTIVE)
                            .filter(user -> !user.isPasswordChangeRequired())
                            .ifPresent(user -> {
                                // ROLE_USER or ROLE_ADMIN, plus the admin role such as ROLE_FINANCE
                                List<SimpleGrantedAuthority> authorities = new ArrayList<>();
                                authorities.add(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));
                                if (user.getAdminRole() != null) {
                                    authorities.add(new SimpleGrantedAuthority(
                                            "ROLE_" + user.getAdminRole().name()));
                                    // the permission codes of the admin role, like PER_APPROVE_WITHDRAWAL
                                    for (String code : permissionService.getPermissionCodes(user.getAdminRole())) {
                                        authorities.add(new SimpleGrantedAuthority(code));
                                    }
                                }

                                UsernamePasswordAuthenticationToken authentication =
                                        new UsernamePasswordAuthenticationToken(mobileNumber, null, authorities);

                                SecurityContextHolder.getContext().setAuthentication(authentication);
                            });
                }
            }
        }

        filterChain.doFilter(request, response);
    }
}