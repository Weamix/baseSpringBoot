package com.basespringboot.service;

import com.basespringboot.dto.LoginDTO;
import com.basespringboot.dto.RegisterDTO;
import com.basespringboot.dto.UserDTO;

public interface AuthService {

    /** Inscrit un utilisateur : mot de passe haché (BCrypt) puis enregistrement en base. */
    UserDTO inscrire(RegisterDTO dto);

    /** Vérifie les identifiants. 401 si invalides. */
    UserDTO verifierIdentifiants(LoginDTO dto);
}