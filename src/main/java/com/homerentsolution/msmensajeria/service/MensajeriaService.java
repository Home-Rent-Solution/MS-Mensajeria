package com.homerentsolution.msmensajeria.service;

import com.homerentsolution.msmensajeria.client.InquilinoClient;
import com.homerentsolution.msmensajeria.dto.MensajeriaRequestDTO;
import com.homerentsolution.msmensajeria.dto.MensajeriaResponseDTO;
import com.homerentsolution.msmensajeria.model.Mensajeria;
import com.homerentsolution.msmensajeria.repository.MensajeriaRepository;

import feign.FeignException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.List;

// Los mensajes que guarda este servicio son, en la práctica, los avisos que envía MS-Reservas
// (por ejemplo, la confirmación de una reserva). En esos avisos el emisor es el número de la
// reserva y el receptor es el inquilino, así que ambos números pueden coincidir.
@Service
public class MensajeriaService {

    private static final Logger log =
            LoggerFactory.getLogger(MensajeriaService.class);

    private final MensajeriaRepository repository;
    private final InquilinoClient inquilinoClient;

    @Autowired
    public MensajeriaService(MensajeriaRepository repository, InquilinoClient inquilinoClient) {
        this.repository = repository;
        this.inquilinoClient = inquilinoClient;
    }

    public List<MensajeriaResponseDTO> listar() {
        log.info("Consultando todos los mensajes");

        return repository.findAll()
                .stream()
                .map(this::convertirDTO)
                .toList();
    }

    public MensajeriaResponseDTO guardar(MensajeriaRequestDTO dto) {

        log.info("Guardando mensaje de {} a {}",
                dto.getIdEmisor(), dto.getIdReceptor());

        Mensajeria mensaje = new Mensajeria();
        mensaje.setContenido(dto.getContenido());
        mensaje.setIdEmisor(dto.getIdEmisor());
        mensaje.setIdReceptor(dto.getIdReceptor());
        mensaje.setFecha(LocalDateTime.now());

        Mensajeria guardado = repository.save(mensaje);

        return convertirDTO(guardado);
    }

    public MensajeriaResponseDTO buscarPorId(Long id) {

        Mensajeria mensaje = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Mensaje no encontrado"));

        return convertirDTO(mensaje);
    }

    public MensajeriaResponseDTO actualizar(Long id, MensajeriaRequestDTO dto) {

        log.info("Actualizando mensaje {}", id);

        Mensajeria mensaje = repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Mensaje no encontrado"));

        mensaje.setContenido(dto.getContenido());
        mensaje.setIdEmisor(dto.getIdEmisor());
        mensaje.setIdReceptor(dto.getIdReceptor());

        Mensajeria actualizado = repository.save(mensaje);

        return convertirDTO(actualizado);
    }

    public void eliminar(Long id) {

        Mensajeria mensaje = repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Mensaje no encontrado"));

        repository.delete(mensaje);
    }

    public List<MensajeriaResponseDTO> buscarPorEmisor(Long idEmisor) {

        List<Mensajeria> mensajes =
                repository.findByIdEmisorOrderByFechaDesc(idEmisor);

        if (mensajes.isEmpty()) {
            throw new RuntimeException("No existen mensajes para este emisor");
        }

        return mensajes.stream()
                .map(this::convertirDTO)
                .toList();
    }

    public List<MensajeriaResponseDTO> buscarPorReceptor(Long idReceptor) {

        List<Mensajeria> mensajes =
                repository.findByIdReceptorOrderByFechaDesc(idReceptor);

        if (mensajes.isEmpty()) {
            throw new RuntimeException("No existen mensajes para este receptor");
        }

        return mensajes.stream()
                .map(this::convertirDTO)
                .toList();
    }

    // GET /mensajes/mis-mensajes: los avisos del inquilino de la sesión, del más nuevo al más antiguo.
    // Si todavía no tiene avisos, la lista viene vacía (no es un error).
    public List<MensajeriaResponseDTO> misMensajes(String correo) {

        Long idInquilino;
        try {
            idInquilino = inquilinoClient.obtenerPorEmail(correo).getIdInquilino();
        } catch (FeignException e) {
            throw new RuntimeException("Tu cuenta no tiene un perfil de inquilino");
        }

        return repository.findByIdReceptorOrderByFechaDesc(idInquilino)
                .stream()
                .map(this::convertirDTO)
                .toList();
    }

    public List<MensajeriaResponseDTO> buscarConversacion(
            Long idEmisor,
            Long idReceptor) {

        List<Mensajeria> mensajes =
                repository.obtenerConversacion(idEmisor, idReceptor);

        if (mensajes.isEmpty()) {
            throw new RuntimeException("No existe conversación");
        }

        return mensajes.stream()
                .map(this::convertirDTO)
                .toList();
    }

    private MensajeriaResponseDTO convertirDTO(Mensajeria mensaje) {

        MensajeriaResponseDTO dto = new MensajeriaResponseDTO();

        dto.setIdMensaje(mensaje.getIdMensaje());
        dto.setContenido(mensaje.getContenido());
        dto.setIdEmisor(mensaje.getIdEmisor());
        dto.setIdReceptor(mensaje.getIdReceptor());
        dto.setFecha(mensaje.getFecha());

        return dto;
    }
}