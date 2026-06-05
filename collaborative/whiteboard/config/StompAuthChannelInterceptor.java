package com.collaborative.whiteboard.config;

import com.collaborative.whiteboard.security.AccountPrincipal;
import com.collaborative.whiteboard.security.CustomUserDetailsService;
import com.collaborative.whiteboard.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Authenticates the STOMP { CONNECT} frame using {Authorization: Bearer &lt;jwt&gt;} in the
 * native STOMP headers (SockJS / stomp.js: { connectHeaders}). Later inbound frames inherit the user
 * on the accessor; we mirror it into {link SecurityContextHolder} for each message and clear after send.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class StompAuthChannelInterceptor implements ChannelInterceptor {

    private static final String HEADER_AUTH = "Authorization";
    private static final String PREFIX = "Bearer ";

    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;

    @Override
    public Message<?> preSend(@NonNull Message<?> message, @NonNull MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (accessor == null) {
            return message;
        }

        if (StompCommand.CONNECT.equals(accessor.getCommand())) {
            List<String> headers = accessor.getNativeHeader(HEADER_AUTH);
            String raw = (headers != null && !headers.isEmpty()) ? headers.getFirst() : null;
            if (raw == null || !raw.startsWith(PREFIX)) {
                log.warn("STOMP CONNECT rejected: missing or invalid Authorization header");
                throw new IllegalArgumentException("Missing JWT on STOMP CONNECT");
            }
            String token = raw.substring(PREFIX.length()).trim();
            if (!jwtService.isTokenValid(token)) {
                throw new IllegalArgumentException("Invalid or expired JWT");
            }
            String email = jwtService.extractEmail(token)
                    .orElseThrow(() -> new IllegalArgumentException("JWT has no subject"));
            AccountPrincipal principal = (AccountPrincipal) userDetailsService.loadUserByUsername(email);
            UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                    principal,
                    null,
                    principal.getAuthorities()
            );
            accessor.setUser(auth);
            SecurityContextHolder.getContext().setAuthentication(auth);
            return message;
        }

        if (accessor.getUser() instanceof UsernamePasswordAuthenticationToken auth) {
            SecurityContextHolder.getContext().setAuthentication(auth);
        }

        return message;
    }

    @Override
    public void afterSendCompletion(
            @NonNull Message<?> message,
            @NonNull MessageChannel channel,
            boolean sent,
            Exception ex
    ) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (accessor != null && accessor.getCommand() != null) {
            SecurityContextHolder.clearContext();
        }
    }
}
