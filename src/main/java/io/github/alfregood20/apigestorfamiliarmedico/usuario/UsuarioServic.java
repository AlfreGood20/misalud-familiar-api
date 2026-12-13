package io.github.alfregood20.apigestorfamiliarmedico.usuario;

import io.github.alfregood20.apigestorfamiliarmedico.configuration.SecurityFacade;
import io.github.alfregood20.apigestorfamiliarmedico.exception.DuplicateException;
import io.github.alfregood20.apigestorfamiliarmedico.exception.RecursoNoEncontradoException;
import io.github.alfregood20.apigestorfamiliarmedico.usuario.dto.CuidadorRequest;
import io.github.alfregood20.apigestorfamiliarmedico.usuario.dto.CuidadorResponse;
import io.github.alfregood20.apigestorfamiliarmedico.usuario.dto.CuidadorUpdate;
import io.github.alfregood20.apigestorfamiliarmedico.usuario.dto.EstadoRequest;
import io.github.alfregood20.apigestorfamiliarmedico.usuario.enums.RolEnum;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioServic {

    private final UsuarioRepo usuarioRepo;
    private final PasswordEncoder encoder;
    private final SecurityFacade securityFacade;

    @Transactional
    public CuidadorResponse crearCuidador(CuidadorRequest request){

        if(usuarioRepo.existsByCorreo(request.correo())){
            throw new DuplicateException("Correo: "+request.correo()+" ,ya se encuentra registrado");
        }

        Usuario cuidador = Usuario.builder()
                .familia(securityFacade.getFamilia())
                .nombre(request.nombre())
                .apellidoPaterno(request.apellidoPaterno())
                .apellidoMaterno(request.apellidoMaterno())
                .correo(request.correo())
                .telefono(request.telefono())
                .contrasenaHash(encoder.encode(request.contrasena()))
                .rol(RolEnum.CUIDADOR)
                .build();

        cuidador = usuarioRepo.save(cuidador);

        return toCuidadorResponse(cuidador);
    }

    @Transactional(readOnly = true)
    public List<CuidadorResponse> obtenerCuidadores(){
        return usuarioRepo.findByFamiliaAndRolOrderByFechaRegistroDesc(securityFacade.getFamilia(), RolEnum.CUIDADOR)
                .stream()
                .map(this::toCuidadorResponse)
                .toList();
    }

    @Transactional
    public CuidadorResponse cambiarEstadoCuidador(Long idCuidador, EstadoRequest request){

        Usuario cuidador = buscarCuidadorDeFamilia(idCuidador);
        cuidador.setEstado(request.estado());

        return toCuidadorResponse(cuidador);
    }

    @Transactional
    public void eliminarCuidador(Long idCuidador){

        Usuario cuidador = buscarCuidadorDeFamilia(idCuidador);

        usuarioRepo.delete(cuidador);
    }

    @Transactional(readOnly = true)
    public CuidadorResponse obtenerDetalleCuidador(Long idCuidador) {

        Usuario cuidador = buscarCuidadorDeFamilia(idCuidador);

        return toCuidadorResponse(cuidador);
    }

    @Transactional
    public CuidadorResponse actualizarCuidador(Long idCuidador, CuidadorUpdate request) {

        Usuario cuidador = buscarCuidadorDeFamilia(idCuidador);

        if (!cuidador.getCorreo().equalsIgnoreCase(request.correo()) && usuarioRepo.existsByCorreo(request.correo())) {
            throw new DuplicateException("Correo: " + request.correo() + " ,ya se encuentra registrado");
        }

        cuidador.setNombre(request.nombre());
        cuidador.setApellidoPaterno(request.apellidoPaterno());
        cuidador.setApellidoMaterno(request.apellidoMaterno());
        cuidador.setCorreo(request.correo());
        cuidador.setTelefono(request.telefono());

        return toCuidadorResponse(cuidador);
    }


    // METODOS REUTILIZABLES
    private Usuario buscarCuidadorDeFamilia(Long idCuidador){
        return usuarioRepo.findByIdAndFamiliaAndRol(idCuidador, securityFacade.getFamilia(), RolEnum.CUIDADOR)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cuidador con ID:" + idCuidador + " no encontrado"));
    }

    private CuidadorResponse toCuidadorResponse(Usuario cuidador){
        return new CuidadorResponse(
                cuidador.getId(),
                cuidador.getNombre(),
                cuidador.getApellidoPaterno(),
                cuidador.getApellidoMaterno(),
                cuidador.getCorreo(),
                cuidador.getTelefono(),
                cuidador.getRol(),
                cuidador.getEstado(),
                cuidador.getFechaRegistro()
        );
    }
}
