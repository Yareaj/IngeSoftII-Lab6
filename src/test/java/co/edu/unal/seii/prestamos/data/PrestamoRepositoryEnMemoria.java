package co.edu.unal.seii.prestamos.data;

import co.edu.unal.seii.prestamos.domain.Prestamo;
import co.edu.unal.seii.prestamos.domain.PrestamoRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Fake: implementación simple y funcional del repositorio (una lista y un contador). */
class PrestamoRepositoryEnMemoria implements PrestamoRepository {

    private final List<Prestamo> prestamos = new ArrayList<>();
    private int contador = 0;

    @Override
    public int siguienteId() {
        contador++;
        return contador;
    }

    @Override
    public void guardar(Prestamo prestamo) {
        prestamos.add(prestamo);
    }

    List<Prestamo> todos() {
        return Collections.unmodifiableList(prestamos);
    }
}
