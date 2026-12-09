package minichess;
import minichess.model.Tabla;

//PRUEBA
public class Main {
    public static void main(String[] args) {
        Tabla tabla = new Tabla();
        tabla.setupInitial();
        System.out.println(tabla);
    }
}
