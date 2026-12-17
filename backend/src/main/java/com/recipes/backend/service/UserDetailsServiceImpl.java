package com.recipes.backend.service;

import com.recipes.backend.repository.UserRepository;
import com.recipes.backend.security.UserFactory;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    public UserDetailsServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // login je ono sto je korisnik ukucao: korisničko ime ili mejl
    @Override
    public UserDetails loadUserByUsername(String login) {
        return userRepository.findByUsernameOrEmail(login, login)
                .map(UserFactory::create)
                .orElseThrow(() -> new UsernameNotFoundException("Korisnik ne postoji"));
    }
}