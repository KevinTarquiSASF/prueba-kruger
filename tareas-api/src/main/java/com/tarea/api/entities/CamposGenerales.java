package com.tarea.api.entities;

import java.util.Date;
import com.tarea.api.utils.Globales;
import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@MappedSuperclass
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CamposGenerales {

    public interface CamposGeneralesCreation {
    }

    public interface CamposGeneralesUpdate {
    }

    @NotNull(groups = CamposGeneralesCreation.class, message = "El estado no puede ser nulo")
    @Pattern(groups = { CamposGeneralesCreation.class,
            CamposGeneralesUpdate.class }, regexp = "[" + Globales.ESTADO_ACTIVO + Globales.ESTADO_INACTIVO
                    + Globales.ESTADO_ANULADO + "]", message = "El estado debe ser A o I")
    protected String estado = Globales.ESTADO_ACTIVO;

    @NotNull(message = "Fecha estado no puede ser nulo")
    @Column(name = "fecha_estado")
    protected Date fechaEstado = new Date();

    @Column(name = "fecha_ingreso", updatable = false)
    protected Date fechaIngreso = new Date();

    @Column(name = "fecha_modificacion", insertable = false)
    protected Date fechaModificacion;

    @Column(name = "observacion_estado")
    protected String observacionEstado;

    @Column(name = "ubicacion_ingreso", updatable = false)
    protected String ubicacionIngreso;

    @Column(name = "ubicacion_modificacion", insertable = false)
    protected String ubicacionModificacion;

    @NotNull(groups = CamposGeneralesCreation.class, message = "El usuario no puede ser nulo")
    @Min(groups = CamposGeneralesCreation.class, value = 1, message = "El código del usuario debe ser mayor a 0")
    @Column(name = "usuario_ingreso", updatable = false)
    protected Long usuarioIngreso;

    @NotNull(groups = CamposGeneralesUpdate.class, message = "El usuario modificación no puede ser nulo")
    @Min(groups = CamposGeneralesUpdate.class, value = 1, message = "El código del usuario debe ser mayor a 0")
    @Column(name = "usuario_modificacion", insertable = false)
    protected Long usuarioModificacion;
}