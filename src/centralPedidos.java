import java.io.*;


public class centralPedidos {
    private static final String apellido = "alvarez";
    private static final int cola=3;
    private static int pedidos=apellido.length()+20;
    private static int consumidores=2+(pedidos%3);
    public static void main(String[] args) throws InterruptedException {

        int consPed=(int)Math.round(pedidos/consumidores);
        Thread[] consumidoresHilos= new Thread[consumidores];
        for(int i=0; i<consumidores; i++){
            if (pedidos%consumidores!=0&&i==consumidores-1){
                consumidoresHilos[i]=new Consumidor(i, consPed+1);
                consumidoresHilos[i].run();
            }else{
                consumidoresHilos[i]=new Consumidor(i, consPed);
                consumidoresHilos[i].run();
            }
        }

    }

    public static class Consumidor extends Thread{
        private int[] rangos= new int[consumidores];
        private int posicion;
        private int rango;
        public Consumidor(int posicion, int rango){
            rangos[posicion]=rango;
            this.posicion=posicion;
            this.rango=rango;
        }

        @Override
        public void run(){
            System.out.println(rangos[posicion]);
        }

    }
}

