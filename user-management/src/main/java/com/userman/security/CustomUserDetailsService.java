package com.userman.security;

import com.userman.entity.User;
import com.userman.entity.UserStatus;
import com.userman.exception.UserAccountException;
import com.userman.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        if (!user.getEnabled()) {
            throw new UserAccountException("Account is disabled");
        }

        if (user.getStatus() == UserStatus.LOCKED) {
            throw new UserAccountException("Account is locked");
        }

        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                user.getEnabled(),
                true, // account non-expired
                true, // credentials non-expired
                user.getStatus() != UserStatus.LOCKED,
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER"))
        );
    }
}
