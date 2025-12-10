package mx.uady.ciudadanovota.observer;

import mx.uady.ciudadanovota.model.Mensaje;

public interface Observer {
    void update(Mensaje mensaje);
}