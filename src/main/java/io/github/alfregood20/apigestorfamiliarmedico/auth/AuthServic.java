package io.github.alfregood20.apigestorfamiliarmedico.auth;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import io.github.alfregood20.apigestorfamiliarmedico.auth.dto.*;
import io.github.alfregood20.apigestorfamiliarmedico.auth.enums.ProveedorAuthEnum;
import io.github.alfregood20.apigestorfamiliarmedico.configuration.CustomUserDetails;
import io.github.alfregood20.apigestorfamiliarmedico.configuration.SecurityFacade;
import io.github.alfregood20.apigestorfamiliarmedico.exception.DuplicateException;
import io.github.alfregood20.apigestorfamiliarmedico.exception.ReglaNegocioException;
import io.github.alfregood20.apigestorfamiliarmedico.familia.Familia;
import io.github.alfregood20.apigestorfamiliarmedico.familia.FamiliaRepo;
import io.github.alfregood20.apigestorfamiliarmedico.familia.dto.FamiliaResponse;
import io.github.alfregood20.apigestorfamiliarmedico.integrante.Integrante;
import io.github.alfregood20.apigestorfamiliarmedico.integrante.IntegranteRepo;
import io.github.alfregood20.apigestorfamiliarmedico.integrante.enums.ParentescoEnum;
import io.github.alfregood20.apigestorfamiliarmedico.usuario.Usuario;
import io.github.alfregood20.apigestorfamiliarmedico.usuario.UsuarioRepo;
import io.github.alfregood20.apigestorfamiliarmedico.usuario.enums.RolEnum;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.Collection;
import java.util.Collections;

@Service
@RequiredArgsConstructor
public class AuthServic {

    private final FamiliaRepo familiaRepo;
    private final IntegranteRepo integranteRepo;
    private final UsuarioRepo usuarioRepo;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository = new HttpSessionSecurityContextRepository();
    private final SecurityFacade securityFacade;

    @Value("${google.client.id}")
    private String googleClienteId;

    @Transactional
    public RegistroResponse registrar(RegistroRequest request){

        if(usuarioRepo.existsByCorreo(request.correo())){
            throw new DuplicateException("Correo: "+request.correo()+" ,ya se encuentra registrado");
        }

        Familia familia = Familia.builder()
                .nombre(request.familia().nombre()).
                direccion(request.familia().direccion())
                .build();

        familia = familiaRepo.save(familia);

        Usuario usuario = Usuario.builder()
                .familia(familia)
                .nombre(request.nombre())
                .apellidoPaterno(request.apellidoPaterno())
                .apellidoMaterno(request.apellidoMaterno())
                .correo(request.correo())
                .telefono(request.telefono())
                .contrasenaHash(encoder.encode(request.contrasena()))
                .rol(RolEnum.ADMIN)
                .build();

        usuario = usuarioRepo.save(usuario);

        Integrante integranteTitular = Integrante.builder()
                .familia(familia)
                .usuario(usuario)
                .nombre(usuario.getNombre())
                .apellidoPaterno(usuario.getApellidoPaterno())
                .apellidoMaterno(usuario.getApellidoMaterno())
                .fechaNacimiento(request.fechaNacimiento())
                .sexo(request.sexo())
                .parentesco(ParentescoEnum.TITULAR)
                .build();

        integranteRepo.save(integranteTitular);

        return new RegistroResponse(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getApellidoPaterno(),
                usuario.getApellidoMaterno(),
                usuario.getCorreo(),
                usuario.getTelefono(),
                usuario.getEstado().name(),
                new FamiliaResponse(usuario.getFamilia().getId(),
                        usuario.getFamilia().getNombre(),usuario.getFamilia().getDireccion()
                ),
                usuario.getFechaRegistro()
        );
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest requestBody, HttpServletRequest request, HttpServletResponse response){

        Authentication auth = authenticationManager.authenticate(
          new UsernamePasswordAuthenticationToken(requestBody.correo(), requestBody.contrasena())
        );

        // evita session fixation si ya existía una sesión
        if (request.getSession(false) != null) {
            request.changeSessionId();
        }

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response);

        CustomUserDetails user = (CustomUserDetails) auth.getPrincipal();
        return new LoginResponse(
                "Login exitoso",
                user.getUsername(),
                user.getRol()
        );
    }

    @Transactional
    public LoginResponse loginGoogle(
            LoginGoogleRequest body,
            HttpServletRequest request,
            HttpServletResponse response
    ){
        GoogleIdToken.Payload payload = verificarTokenGoogle(body.idToken());

        if(!payload.getEmailVerified()){
            throw new ReglaNegocioException("El correo de Google no está verificado");
        }

        // CUANDO EL USUARIO SE REGISTRA POR PRIMERA VEZ
        Usuario usuario = usuarioRepo.findByGoogleId(payload.getSubject()).orElse(null);
        if(usuario == null){

            usuario = usuarioRepo.findByCorreo(payload.getEmail()).orElse(null);

            // SI EL USUARIO NO ESTA REGISTRADO LO REGISTRAMOS
            if(usuario == null){
                Familia familia = Familia.builder()
                        .nombre((String) payload.get("family_name") != null ? (String) payload.get("family_name") : "Indefinido")
                        .build();

                familia = familiaRepo.save(familia);

                usuario = Usuario.builder()
                        .familia(familia)
                        .nombre((String) payload.get("given_name"))
                        .apellidoPaterno((String) payload.get("family_name"))
                        .correo(payload.getEmail())
                        .fotoPerfil((String) payload.get("picture"))
                        .rol(RolEnum.ADMIN)
                        .googleId(payload.getSubject())
                        .proveedorAuth(ProveedorAuthEnum.GOOGLE)
                        .build();

                usuarioRepo.save(usuario);
            } else {
                usuario.setGoogleId(payload.getSubject());
                if (usuario.getFotoPerfil() == null) {
                    usuario.setFotoPerfil((String) payload.get("picture"));
                }
                usuario = usuarioRepo.save(usuario);
            }
        }

        // INICIAMOS SESSION
        CustomUserDetails userDetails = new CustomUserDetails(usuario);
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                userDetails, null, userDetails.getAuthorities()
        );

        if (request.getSession(false) != null) {
            request.changeSessionId();
        }

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response);

        return new LoginResponse(
                "Login con Google exitoso",
                userDetails.getUsername(),
                userDetails.getRol()
        );
    }

    private GoogleIdToken.Payload verificarTokenGoogle(String idTokenString){

        GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(
                new NetHttpTransport(),
                GsonFactory.getDefaultInstance()
        )
                .setAudience(Collections.singletonList(googleClienteId))
                .build();

        try {
            GoogleIdToken idToken = verifier.verify(idTokenString);

            if(idToken == null){
                throw new BadCredentialsException("No se pudo validar la firma del token de Google");
            }

            return idToken.getPayload();
        } catch (GeneralSecurityException | IOException e) {
            throw new BadCredentialsException("No se pudo validar la firma del token de Google");
        } catch (BadCredentialsException e) {
            throw e;
        }
    }

    @Transactional
    public MeResponse actualizarPerfil(PerfilUpdate request) {

        Usuario autenticado = securityFacade.getUsuarioActual();

        if (!autenticado.getCorreo().equalsIgnoreCase(request.correo())
                && usuarioRepo.existsByCorreo(request.correo())) {
            throw new DuplicateException("Correo: "+request.correo()+" ,ya se encuentra registrado");
        }

        autenticado.setNombre(request.nombre());
        autenticado.setApellidoPaterno(request.apellidoPaterno());
        autenticado.setApellidoMaterno(request.apellidoMaterno());
        autenticado.setCorreo(request.correo());
        autenticado.setTelefono(request.telefono());

        securityFacade.getPrincipal().setUsuario(autenticado);

        return new MeResponse(
                autenticado.getId(),
                autenticado.getNombre(),
                autenticado.getApellidoPaterno(),
                autenticado.getApellidoMaterno(),
                autenticado.getCorreo(),
                autenticado.getTelefono(),
                autenticado.getRol(),
                autenticado.getFechaRegistro()
        );
    }

    @Transactional
    public void cambiarContrasena(PerfilContrasenaUpdate request) {
        Usuario autenticado = securityFacade.getUsuarioActual();

        if (!encoder.matches(request.contrasenaActual(), autenticado.getContrasenaHash())) {
            throw new ReglaNegocioException("La contraseña actual es incorrecta");
        }

        if (encoder.matches(request.nuevaContrasena(), autenticado.getContrasenaHash())) {
            throw new ReglaNegocioException("La nueva contraseña debe ser diferente a la actual");
        }

        autenticado.setContrasenaHash(encoder.encode(request.nuevaContrasena()));
    }

    @Transactional(readOnly = true)
    public MeResponse autenticado() {
        Usuario autenticado = securityFacade.getUsuarioActual();

        return new MeResponse(
                autenticado.getId(),
                autenticado.getNombre(),
                autenticado.getApellidoPaterno(),
                autenticado.getApellidoMaterno(),
                autenticado.getCorreo(),
                autenticado.getTelefono(),
                autenticado.getRol(),
                autenticado.getFechaRegistro()
        );
    }
}
