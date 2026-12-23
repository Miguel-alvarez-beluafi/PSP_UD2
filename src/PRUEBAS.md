# Pruebas.md
## Pruebas
### Reparto de rangos
Los rangos no se pisan y la suma es completa porque incluyen el resto de las operaciones con cociente!=0. Los resultados son los que pide el enunciado.
### Pausa y reanudacion
El trabajador cumple las indicaciones, y es visible además gracias a los sleep().
### Contador inseguro
Siempre devuelve como resultado la mitad de lo que debería porque solo se produce el incremento de verdad 1 vez.
### Contador seguro
El resultado coincide con lo que pide el enunciado.
### Central normal
Todos los identificadores se procesan correctamente y se comprueba que así sea gracias a un array de booleanos.
### Central Fallo
Se para el productor y a raiz de ello el resto de hilos, mostrandose en consecuencia 4 mensajes de error distintos.
### Tres ejecuciones normales
Los resultados son los esperados.
## Respuestas razonadas
### Apartado A
Todos los hilos tienen el mismo PID por la sencilla razón de que pertenecen al mismo proceso.  
Los resultados deben consultarse después del join() porque así nos aseguramos de que hayan termiando el trabajo.
### Apartado B
getState() no es una garantía porque al fuincionar los hilos de forma asíncrona este resultado puede haber cambiado en cualquier momento.
### Apartado C
Una actualización se pierde básicamente porque los dos hilos actuan sobre el mismo dato, de forma que al final se queda el dato del hilo que más tarde haya reescrito el valor original.  
Encuanto a volatile, no lo he encontrado en mis apuntes ni los códigos de clase pero según la IA la idea general es que este campo le da prioridad al hilo que ejecuta, pero si la lectura se ha hecho antes de contador++ da igual que tenga prioridad.
## Cuestionario final
**1** Que no funcionarían bien las variables static del objeto del hilo. Esto se puede ver por ejemplo en el apartado D si iniciasen los trabajadores con un run()  
**2** Que perderíamos la sincronía que pretendemos. Ele ejemplo está nuevamente en el apartado D, donde si ponemos el join() del productor delante del start() de los trabajadores el proceso se quedaría bloqueado porque estos no extraerían nada y la cola se quedaría llena.  
Si se pusiera dentro del bucle que inicia a los trabajadores solo funcionaría uno de ellos.  
**3** wait() está dentro de un bucle para que se despierte si se cumple la condición de este y no en un notofyAll() cualquiera.  
**4** Porque si no el resto de hilos se quedan colgando sin que nadie les avise de que se han acabado los identificadores.  
**5** Pueden pasar muchas cosas pero entiendo que el enunciado se refiere a que los hilos nunca terminan sus trabajos.  
**6** Porque trabajan de forma asíncrona.
