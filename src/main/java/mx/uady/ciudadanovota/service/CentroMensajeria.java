package mx.uady.ciudadanovota.service;

import mx.uady.ciudadanovota.model.Ciudadano;
import mx.uady.ciudadanovota.model.DistritoModel;
import mx.uady.ciudadanovota.model.Mensaje;
import mx.uady.ciudadanovota.observer.Observer;
import mx.uady.ciudadanovota.observer.Subject;

import java.util.*;

public class CentroMensajeria implements Subject {

    private Map<DistritoModel, List<Observer>> suscriptoresPorZona;

    public CentroMensajeria() {
        this.suscriptoresPorZona = new HashMap<>();
    }

    @Override
    public void subscribe(DistritoModel distrito, Observer observador) {
        if (!suscriptoresPorZona.containsKey(distrito)) {
            suscriptoresPorZona.put(distrito, new ArrayList<>());
        }
        suscriptoresPorZona.get(distrito).add(observador);
    }

    @Override
    public void unsubscribe(DistritoModel distrito, Observer observador) {
        List<Observer> lista = suscriptoresPorZona.get(distrito);
        if (lista != null) {
            lista.remove(observador);
        }
    }

    @Override
    public void notifyDistrito(DistritoModel distrito, Mensaje mensaje) {
        List<Observer> lista = suscriptoresPorZona.get(distrito);
        if (lista != null) {
            for (Observer obs : lista) {
                obs.update(mensaje);
            }
        }
    }

    @Override
    public void notifyAllDistritos(Mensaje mensaje) {
        for (List<Observer> grupo : suscriptoresPorZona.values()) {
            for (Observer obs : grupo) {
                obs.update(mensaje);
            }
        }
    }

    public void enviarRecordatorioNoVotantes(List<Ciudadano> todosCiudadanos, Mensaje mensaje) {
        for (Ciudadano c : todosCiudadanos) {
            if (c.getVotoCorredor() == null || c.getVotoProyecto() == null) {
                c.update(mensaje);
            }
        }
    }

    public void enviarRecordatorioNoVotantesPorDistrito(DistritoModel distrito, List<Ciudadano> ciudadanos, Mensaje mensaje) {
        for (Ciudadano c : ciudadanos) {
            if (c.getDistritoAsignado().equals(distrito)) {
                if (c.getVotoCorredor() == null || c.getVotoProyecto() == null) {
                    c.update(mensaje);
                }
            }
        }
    }

    public void registrarCiudadanosDeDistrito(DistritoModel distrito, List<Ciudadano> ciudadanos) {
        for (Ciudadano c : ciudadanos) {
            if (c.getDistritoAsignado().equals(distrito)) {
                subscribe(distrito, c);
            }
        }
    }
}