package com.codekeys.auth.entite;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.Collection;
import java.util.List;
import java.util.Set;

@AllArgsConstructor
public enum TypeDeRole {
    UTILISATEUR(
            Set.of(TypePermission.UTILISATEUR_CREATE_AVIS)
    ),
    ADMINISTRATEUR(
            Set.of(
                    TypePermission.UTILISATEUR_CREATE_AVIS,
                    TypePermission.ADMINISTRATEUR_CREATE,
                    TypePermission.ADMINISTRATEUR_READ,
                    TypePermission.ADMINISTRATEUR_UPDATE,
                    TypePermission.ADMINISTRATEUR_DELETE,
                    TypePermission.MANAGER_CREATE,
                    TypePermission.MANAGER_READ,
                    TypePermission.MANAGER_UPDATE,
                    TypePermission.MANAGER_DELETE_AVIS
            )
    ),
    MANAGER(
            Set.of(
                    TypePermission.MANAGER_CREATE,
                    TypePermission.MANAGER_READ,
                    TypePermission.MANAGER_UPDATE,
                    TypePermission.MANAGER_DELETE_AVIS
            )
    );

    @Getter
    Set<TypePermission> permissions;

    public Collection<? extends GrantedAuthority> getAuthorities() {
        List<SimpleGrantedAuthority> grantedAuthorities = new java.util.ArrayList<>(this.getPermissions().stream().map(
                permission -> new SimpleGrantedAuthority(permission.name())
        ).toList());
        grantedAuthorities.add(new SimpleGrantedAuthority("ROLE_"+this.name()));
        return grantedAuthorities;
    }
}
