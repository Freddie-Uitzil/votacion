package mx.uady.ciudadanovota.observer;

import mx.uady.ciudadanovota.model.DistritoModel;
import mx.uady.ciudadanovota.model.Mensaje;


public interface Subject {
    void subscribe(DistritoModel distrito, Observer o);
    void unsubscribe(DistritoModel distrito, Observer o);
    void notifyDistrito(DistritoModel distrito, Mensaje mensaje);
    void notifyAllDistritos(Mensaje mensaje);
    
}