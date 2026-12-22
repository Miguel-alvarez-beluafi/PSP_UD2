import java.io.*;
import java.sql.SQLOutput;
import java.util.concurrent.CountDownLatch;


public class centralPedidos {
    private static final String apellido = "alvarez";
    private static final int cola=3;
    private static int pedidos=apellido.length()+20;
    private static int consumidores=2+(apellido.length()%3);
    private static int[] rangos= new int[consumidores]; //Aquí para poder acceder después de join()
    private static int[] resultados=new int [consumidores];

    public static void main(String[] args) throws InterruptedException {
        //apartadoUno();
        apartadoDos();
    }
    public static void apartadoUno() throws InterruptedException {

        //DICISIÓN DEL TRABAJO Y LANZAMIENTO DE HILOS

        int consPed=(int)Math.round(pedidos/consumidores);
        Thread[] consumidoresHilos= new Thread[consumidores];
        for(int i=0; i<consumidores; i++){
            if (pedidos%consumidores!=0&&i==consumidores-1){
                consumidoresHilos[i]=new Consumidor(i, consPed*(i+1)+(pedidos%consumidores));
            }else{
                consumidoresHilos[i]=new Consumidor(i, consPed*(1+i));
            }
            consumidoresHilos[i].setName("CONDSUMIDOR_"+i);
            consumidoresHilos[i].start();
        }
        for (Thread consumidor:consumidoresHilos){
            try{
                consumidor.join();
            }finally {
                consumidor.interrupt();
            }
        }
        //SUMA DE RESULTADOS
        System.out.println("Los consumidores han terminado sus pedidos.");
        int resultado=0;
        for(int result:resultados){
            resultado+=result;
        }

        //COMPARACIÓN CON LA FÓRMULA PROPUESTA

        System.out.println("La suma de los trabajadores da "+resultado+".");
        String comparacion="La comparación de "+resultado+" con N*(N+1/2), que es igual a "+pedidos*(pedidos+1)/2+", es";
        if(resultado==(pedidos*(pedidos+1)/2)){
            comparacion+=" igual.";
        }else if(resultado>(pedidos*(pedidos+1)/2)){
            comparacion+=" superior";
        }else{
            comparacion+=" inferior";
        }
        System.out.println(comparacion);
    }

    public static class Consumidor extends Thread{
        private int posicion;
        private int rango;
        public Consumidor(int posicion, int rango){
            rangos[posicion]=rango;
            this.posicion=posicion;
            this.rango=rango;
        }

        @Override
        public void run(){
            int min=posicion==0?1:rangos[posicion-1]+1;
            int max=rangos[posicion];

            System.out.println("Rango de "+currentThread().getName()+"(PID: "+ProcessHandle.current().pid()+"): "+min+"-"+max);
            int prov=0;
            for (int i=min; i<=max; i++){
                prov+=i;
            }
            resultados[posicion]=prov;
            System.out.println("El resultado de "+currentThread().getName()+"(PID: "+ProcessHandle.current().pid()+"): "+prov);
        }

    }

    public static class Cooperativa implements Runnable{
        private final Object monitor = new Object();
        static boolean pedido=true;
        private final CountDownLatch puerta = new CountDownLatch(1);


        public void pausaInicio() throws InterruptedException {
            puerta.await();
        }
        void pausar() throws InterruptedException {
            synchronized (monitor){
                pedido=true;
            }
        }
        void reanudar(){
            synchronized (monitor){
                pedido=false;
                monitor.notifyAll();
            }
        }
        @Override
        public void run(){
            int iteraciones=0;
            try{
                while(!Thread.currentThread().isInterrupted()){
                    synchronized (monitor){
                        while (pedido) {
                            puerta.countDown();
                            monitor.wait();
                        }
                    }
                    iteraciones++;
                    System.out.println("Iteración número "+iteraciones);
                    Thread.sleep(1000);
                };
            }catch(InterruptedException e){
                Thread.currentThread().interrupt();
                System.out.println("Interrupción atendida. Número e iteraciones: "+iteraciones);
            }finally{
                System.out.println("Trabajador finalizado");
            }
        }
    }

    public static void apartadoDos() throws InterruptedException{
        Cooperativa cooperativa=new Cooperativa();
        Thread hiloTrabajador = new Thread(cooperativa, "trabajador");
        System.out.println("Antes: "+hiloTrabajador.getState());

        hiloTrabajador.start();
        try{
            cooperativa.pausaInicio();

            System.out.println("Observación final: "+hiloTrabajador.getState());
            cooperativa.reanudar();
            Thread.sleep(1000);
            System.out.println("MAIN: solicitar pausa");
            cooperativa.pausar();
            Thread.sleep(700);
            System.out.println("Observación pausa: "+hiloTrabajador.getState());
            System.out.println("Main: reanudar.");
            cooperativa.reanudar();
            Thread.sleep(2000);

        }finally {
            System.out.println("MAIN: solicitar información");
            hiloTrabajador.interrupt();
            hiloTrabajador.join();

            System.out.println("Despues: "+hiloTrabajador.getState());
        }
    }
}

