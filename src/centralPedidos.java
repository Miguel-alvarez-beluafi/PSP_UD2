import java.io.*;
import java.sql.SQLOutput;
import java.util.Locale;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;


public class centralPedidos {
    private static final String apellido = "alvarez";
    private static final int cola=3;
    private static int pedidos=apellido.length()+20;
    private static int consumidores=2+(apellido.length()%3);
    private static int[] rangos= new int[consumidores]; //Aquí para poder acceder después de join()
    private static int[] resultados=new int [consumidores];

    public static void main(String[] args) throws InterruptedException {

        switch(args[0].toString().toLowerCase().charAt(0)){
            case 'a':
                apartadoUno();
                break;
            case 'b':
                apartadoDos();
                break;
            case 'c':
                apartadoTres();
                break;
            case 'd':
                if(args[0].toString().split("-")[1].equals("fallo")){
                    apartadoCuatro(false);
                }else{
                    apartadoCuatro(true);
                }
                break;
            default:
                System.out.println("Parámetros introducidos incorrectos");
        }

    }
//APARTADO A
    public static void apartadoUno() throws InterruptedException {
        System.out.println("---------------------------------------APARTADO UNO---------------------------------------");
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
//APARTADO B
    public static class Cooperativa implements Runnable{
        private static final Object monitor = new Object();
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
        System.out.println("---------------------------------------APARTADO DOS---------------------------------------");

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
//APARTADO C
    private static int cantidad=0;
    public static class CarreraInsegura extends Thread{
        static final CyclicBarrier barrera = new CyclicBarrier(2,()->
                System.out.println("Han llegado todos los hilos"));
        int REPETICIONES=1000+pedidos;
        @Override
        public void run() {
            try {
                for(int i=0; i<REPETICIONES; i++){
                    int prov=cantidad;
                    barrera.await();
                    cantidad=prov+1;
                }
            }catch(InterruptedException e){
                System.out.println(e);
                Thread.currentThread().interrupt();
            }catch(BrokenBarrierException e){
                System.out.println(e);
            }

        }
    }
    public static class CarreraSegura extends Thread{
        static final Object monitor = new Object();
        int REPETICIONES=1000+pedidos;

        void sumar(){
            synchronized (monitor){
                cantidad++;
            }
        }
        @Override
        public void run(){
            for(int i=0; i<REPETICIONES; i++){
                sumar();
            }
        }
    }
    public static void apartadoTres() throws InterruptedException{
        System.out.println("---------------------------------------APARTADO TRES---------------------------------------");

        Thread[] inseguroArray= new Thread[2];
        for(int i=0; i<2; i++){
            inseguroArray[i]=new CarreraInsegura();
            inseguroArray[i].start();
        }
        for(Thread inseguro:inseguroArray){
            try{
                inseguro.join();
            }finally{
                inseguro.interrupt();
            }
        }
        System.out.println("El resultado de la carrera insegura deberia ser 20 pero es: "+cantidad);
        cantidad=0;
        Thread[] seguroArray= new Thread[2];
        for(int i=0; i<2; i++){
            seguroArray[i]=new CarreraSegura();
            seguroArray[i].start();
        }
        for(Thread seguro:seguroArray){
            try{
                seguro.join();
            }finally{
                seguro.interrupt();
            }
        }
        System.out.println("El resultado de la carrera segura deberia ser 20 y, efectivamente, es "+cantidad);

    }
//APARTADO D
    private static BlockingQueue<Integer> capacidad =new ArrayBlockingQueue<>(3);
    private static int provisional=0;
    private static AtomicReference<Throwable> fallo = new AtomicReference<>();
    private static boolean[] listos=new boolean[pedidos];
    public static class Productor extends Thread{
        static int FIN=-1;
        boolean correcto=true;
        Productor(boolean correcto){
            this.correcto=correcto;
        }
        @Override
        public void run(){
            try{
                for(int i=0; i<pedidos; i++){
                    if(!correcto){
                        if(i==5){
                            throw new IllegalStateException("Fallo programado del productor");
                        }
                    }
                    if(fallo.get()!=null){
                        throw new IllegalStateException("FALLO EN LA DEMOSTRACIÓN",fallo.get());
                    }
                    capacidad.put(i);
                }
                System.out.println("Se han producido todos los ID");
                for(int i =0; i<3;i++){
                    capacidad.put(FIN);
                }
            }catch(InterruptedException e){
                currentThread().interrupt();
                fallo.compareAndSet(null, e);
                System.out.println(e);
            }
        }
    }
    public static class Trabajador extends Thread{
        private static final Object monitor=new Object();
        private  boolean aviso=false;
        @Override
        public void run(){
            System.out.println(Thread.currentThread().getName()+" empieza a trabajar");
            while(!aviso){
                try{
                    if(fallo.get()!=null){
                        throw new IllegalStateException("FALLO EN LA DEMOSTRACIÓN",fallo.get());
                    }
                    int ident=capacidad.take();
                    if(ident!=-1){
                        synchronized (monitor){
                            //Con la siguiente línea se asegura que no se repitan identificacodres
                            if (listos[ident]){
                                throw new IllegalStateException("¡El identificador ya ha sido procesado!");
                            }
                            provisional+=ident+1;
                            listos[ident]=true;
                            System.out.println(Thread.currentThread().getName()+"-> resultado del id "+ident+" es "+provisional);
                        }
                    }else{
                        aviso=true;
                    }
                }catch (InterruptedException e){
                    currentThread().interrupt();
                    fallo.compareAndSet(null, e);
                    System.out.println(e);
                }
            }
            System.out.println(Thread.currentThread().getName()+" ha termiando su jornada.");

        }
    }
    public static void apartadoCuatro(boolean correcto){
        System.out.println("---------------------------------------APARTADO TRES ("+(correcto?"correcto":"fallo")+")---------------------------------------");

        System.out.println("Arrancando productor");
        for(boolean puesto:listos){
            puesto=false;
        }
        Productor productor=new Productor(correcto);
        productor.setUncaughtExceptionHandler((hiloFallo, e)->{
            fallo.set(e);
            hiloFallo.interrupt();
            System.out.println("ERROR EN "+hiloFallo.getName()+": "+e);
        });
        productor.start();

        System.out.println("Arrancando trabajadores");

        Thread[] trabajadores=new Thread[consumidores];
        for(int i=0; i<consumidores; i++){
            trabajadores[i]=new Trabajador();
            trabajadores[i].setName("Trabajador_"+i);
            trabajadores[i].setUncaughtExceptionHandler((hiloFallo, e)->{
                fallo.set(e);
                hiloFallo.interrupt();
                System.out.println("ERROR EN "+hiloFallo.getName()+": "+e);
            });
            trabajadores[i].start();
        }

        try{
            productor.join(2000);
        } catch (InterruptedException e) {
            productor.interrupt();
            System.out.println(e);
        }
        for(Thread trabajador:trabajadores){
            try{
                trabajador.join(2000);
            } catch (InterruptedException e) {
                System.out.println(e);
                trabajador.interrupt();
            }
        }
        for(boolean taquilla:listos){
            if(!taquilla){
                throw new IllegalStateException("Hay identificadores sin operar.");
            }
        }
        if(fallo.get()!=null){
            System.out.println("Se han producido errores y no se ha completado la jornada de trabajo.");
        }else{
            System.out.println(provisional==(pedidos*(pedidos+1)/2)?"El resultado es correcto: "+provisional:"El resultado es "+provisional+" cuando debería ser "+(provisional=(pedidos*(pedidos+1)/2)));
        }

    }
}

