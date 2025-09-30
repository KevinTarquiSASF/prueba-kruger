package com.tarea.api.utils;

import java.beans.PropertyDescriptor;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.stereotype.Service;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;
import org.hibernate.exception.DataException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

@Service
public class FuncionesGenerales {

    public void validar(Object objeto, Class<?> group) {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        Validator validator = factory.getValidator();
        Set<ConstraintViolation<Object>> violations = validator.validate(objeto, group);
        if (!violations.isEmpty()) {
            System.out.println("HUBO UN PROBLEMA CON VALIDACION DE PERFIL");
            List<String> errores = new ArrayList<String>();
            for (ConstraintViolation<Object> violation : violations) {
                errores.add(violation.getMessage());
            }
            throw new DataException(errores.toString(), null);
        }
    }

    public boolean dentroDeRangoFechas(Date fechaDesdePost, Date fechaHastaPost, Date fechaDesdeDB, Date fechaHastaDB) {
        return ((fechaDesdePost.equals(fechaDesdeDB)
                || ((fechaDesdePost.after(fechaDesdeDB) && fechaDesdePost.before(fechaHastaDB))))
                || (fechaHastaPost.equals(fechaHastaDB)
                        || (fechaHastaPost.after(fechaDesdeDB) && fechaDesdePost.before(fechaDesdeDB))));
    }

    // public String validarSexo(String sexo) {
    // sexo = sexo.toUpperCase();
    // if (!(sexo.equals(Globales.SEXO_FEMENINO) ||
    // sexo.equals(Globales.SEXO_MASCULINO))) {
    // throw new DataIntegrityViolationException("Sexo no válido: " + sexo + ", solo
    // puede ser "
    // + Globales.SEXO_MASCULINO + " o " + Globales.SEXO_FEMENINO);
    // }
    // return sexo;
    // }

    public boolean validacionFechas(Date fechaHasta, Date fechaDesde) {
        return fechaHasta.before(fechaDesde);
    }

    public Date normalizarFecha(Date fecha) {
        if (fecha == null)
            return null;
        ZoneId zoneId = ZoneId.systemDefault();
        LocalDate localDate = fecha.toInstant().atZone(zoneId).toLocalDate();
        return Date.from(localDate.atStartOfDay(zoneId).toInstant());
    }

    public void validarUriRequest(HttpServletRequest request) {
        String requestURI = request.getRequestURI();
        if (requestURI.contains("//"))
            throw new DataIntegrityViolationException("La URL no puede contener '//' en el path");
    }

    public String valid(String valor) {
        if (valor != null)
            return valor.trim();
        else
            return "";
    }

    public String validText(String nuevoValor, String valorActual) {
        return (nuevoValor != null && !nuevoValor.trim().isEmpty()) ? nuevoValor : valorActual;
    }

    public <T> T validCampo(T nuevoValor, T valorActual) {
        return nuevoValor != null ? nuevoValor : valorActual;
    }

    public Integer validInteger(Integer nuevoValor, Integer valorActual) {
        return nuevoValor != null ? nuevoValor : valorActual;
    }

    public <E, D> E merge(E entity, D dto) {
        BeanWrapper src = new BeanWrapperImpl(dto);
        BeanWrapper trg = new BeanWrapperImpl(entity);

        for (PropertyDescriptor pd : src.getPropertyDescriptors()) {
            String name = pd.getName();
            if ("class".equals(name) || "rolId".equals(name))
                continue;

        if (trg.isWritableProperty(name)) {
            Object value = src.getPropertyValue(name);
            if (value != null) {
                if (value instanceof String && ((String) value).trim().isEmpty())
                    continue;
                trg.setPropertyValue(name, value);
            }
        }
    }
        return entity;
    }

    public <T> T mapearObjDeserializado(Object objDeserializado, Class<T> tipoValueClass) {
        ObjectMapper objMapper = new ObjectMapper();
        objMapper.setDateFormat(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"));
        objMapper.registerModule(new JavaTimeModule());
        return objMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
                .convertValue(objDeserializado, tipoValueClass);
    }

    public <T> List<T> mapearListaDeserializada(Object objDeserializado, Class<T> tipoValueClass) {
        ObjectMapper objMapper = new ObjectMapper();
        objMapper.setDateFormat(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"));
        objMapper.registerModule(new JavaTimeModule());
        objMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

        return objMapper.convertValue(objDeserializado,
                objMapper.getTypeFactory().constructCollectionType(List.class, tipoValueClass));
    }

    public <T> List<T> mapearListObjDeserializado(Object objDeserializado, Class<T> tipoValueClass) throws Exception {
        List<T> lista;
        ObjectMapper objMapper = new ObjectMapper();
        objMapper.configure(MapperFeature.ACCEPT_CASE_INSENSITIVE_PROPERTIES, true);
        objMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        objMapper.setDateFormat(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"));

        try {
            lista = objMapper.readValue(objMapper.writeValueAsString(objDeserializado),
                    objMapper.getTypeFactory().constructCollectionType(List.class, tipoValueClass));
        } catch (Exception ex) {
            throw new Exception("Error en formato mapearListObjDeserializado " + "|" + ex.getMessage());
        }
        return lista;
    }

    public <T, V> Page<T> mapearPageObjDeserializado(Page<V> pageDeserializada, Class<T> tipoValueClass)
            throws Exception {
        Page<T> page;
        ObjectMapper objMapper = new ObjectMapper();
        objMapper.configure(MapperFeature.ACCEPT_CASE_INSENSITIVE_PROPERTIES, true);
        objMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        objMapper.setDateFormat(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"));

        try {
            // Deserializar los elementos de la lista de la página
            List<T> lista = objMapper.readValue(objMapper.writeValueAsString(pageDeserializada.getContent()),
                    objMapper.getTypeFactory().constructCollectionType(List.class, tipoValueClass));

            // Crear una nueva página con los mismos parámetros de paginación
            page = new PageImpl<>(lista, pageDeserializada.getPageable(), pageDeserializada.getTotalElements());
        } catch (Exception ex) {
            throw new Exception("Error en formato mapearPageObjDeserializado " + "|" + ex.getMessage());
        }
        return page;
    }

    public <T> T mapearObjDeserializadoRequestParam(String strDeserializado, Class<T> tipoValueClass)
            throws JsonProcessingException {
        ObjectMapper objMapper = new ObjectMapper();
        objMapper.setDateFormat(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"));
        objMapper.configure(MapperFeature.ACCEPT_CASE_INSENSITIVE_PROPERTIES, true);
        return objMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false).readValue(strDeserializado,
                tipoValueClass);
    }

    public void formatearFechasFiltro(Date fechaDesde, Date fechaHasta) {
        if (fechaHasta != null) {
            LocalDateTime localDateTime = fechaHasta.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
            localDateTime = localDateTime.withHour(23).withMinute(59).withSecond(59).withNano(0);
            fechaHasta = Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
        }
        if (fechaDesde != null) {
            LocalDateTime localDateTime = fechaDesde.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
            localDateTime = localDateTime.withHour(0).withMinute(0).withSecond(0).withNano(0);
            fechaDesde = Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
        }
    }

    public int obtenerEdad(Date fechaNacimientoDate) {
        LocalDate fechaNacimiento = fechaNacimientoDate.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate();
        LocalDate fechaActual = LocalDate.now();
        return Period.between(fechaNacimiento, fechaActual).getYears();
    }
}