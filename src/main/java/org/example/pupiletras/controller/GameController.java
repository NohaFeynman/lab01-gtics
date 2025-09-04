package org.example.pupiletras.controller;

import org.example.pupiletras.entity.Letra;
import org.example.pupiletras.entity.Palabra;
import org.example.pupiletras.entity.Tablero;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.*;

@Controller
public class GameController {

    // --- VARIABLES DEL JUEGO ---
    // Guardarán el estado del juego actual.
    Tablero tablero = new Tablero();
    ArrayList<Palabra> listaPalabras = new ArrayList<>();
    ArrayList<Palabra> palabrasEncontradas = new ArrayList<>();
    Letra[][] pupiletrasGrid; // La matriz principal del juego

    // Objeto para generar números aleatorios
    private final Random random = new Random();


    @GetMapping("/pupiletras")
    public String pupiletras(){
        return "creacionpupiletras";
    }

    /**
     * Método principal que se encarga de crear el tablero y prepararlo para el juego.
     */
    @PostMapping("/crear")
    public String crearTablero(@RequestParam("ejeX") int ejeX,
                               @RequestParam("ejeY") int ejeY,
                               @RequestParam("palabras") String palabras) {

        // 1. LIMPIAR DATOS DE PARTIDAS ANTERIORES
        this.listaPalabras.clear();
        this.palabrasEncontradas.clear();
        tablero.setEjeX(ejeX);
        tablero.setEjeY(ejeY);

        // 2. PROCESAR LAS PALABRAS INGRESADAS
        String[] listatemporal = palabras.toUpperCase().split(" "); // Convertimos a mayúsculas
        for (String palabraStr : listatemporal) {
            if (!palabraStr.trim().isEmpty()) {
                listaPalabras.add(new Palabra(palabraStr, palabraStr.length()));
            }
        }

        // 3. CREAR LA MATRIZ Y COLOCAR LAS PALABRAS ALEATORIAMENTE
        this.pupiletrasGrid = new Letra[ejeX][ejeY];
        Collections.shuffle(listaPalabras); // Barajamos para que el orden sea aleatorio

        for (Palabra palabra : listaPalabras) {
            colocarPalabraEnGrid(palabra, ejeX, ejeY);
        }

        // 4. RELLENAR LOS ESPACIOS VACÍOS CON LETRAS ALEATORIAS
        for (int i = 0; i < ejeX; i++) {
            for (int j = 0; j < ejeY; j++) {
                if (pupiletrasGrid[i][j] == null) {
                    char letraAleatoria = (char) (random.nextInt(26) + 'A');
                    pupiletrasGrid[i][j] = new Letra(letraAleatoria, null, 0);
                }
            }
        }

        return "redirect:/jugar";
    }

    /**
     * Muestra la página de juego inicial después de crear el tablero.
     */
    @GetMapping("/jugar")
    public String jugar(Model model) {
        model.addAttribute("tablero", this.pupiletrasGrid);

        // Convertimos la lista de objetos Palabra a un Set de Strings
        Set<String> palabrasEncontradasSet = new HashSet<>();
        for (Palabra p : this.palabrasEncontradas) {
            palabrasEncontradasSet.add(p.getPalabra());
        }
        model.addAttribute("palabrasEncontradasSet", palabrasEncontradasSet);

        return "juego";
    }

    /**
     * PASO 1 (POST): Recibe las coordenadas del formulario, procesa la búsqueda
     * y REDIRIGE a la URL /buscar.
     */
    @PostMapping("/buscar")
    public String procesarBusqueda(@RequestParam("primeraCoordenada") String primeraCoordenada,
                                   @RequestParam("segundaCoordenada") String segundaCoordenada,
                                   RedirectAttributes redirectAttributes) {

        try {
            String[] coor1 = primeraCoordenada.split(",");
            String[] coor2 = segundaCoordenada.split(",");

            // --- AJUSTE CLAVE: Restamos 1 a las coordenadas del usuario ---
            // El usuario ve 1..N, pero el array es 0..N-1
            int filaInicio = Integer.parseInt(coor1[0].trim()) - 1;
            int colInicio = Integer.parseInt(coor1[1].trim()) - 1;
            int filaFin = Integer.parseInt(coor2[0].trim()) - 1;
            int colFin = Integer.parseInt(coor2[1].trim()) - 1;

            String palabraFormada = extraerPalabraDeCoordenadas(filaInicio, colInicio, filaFin, colFin);

            boolean encontrada = false;
            for (Palabra p : listaPalabras) {
                if (p.getPalabra().equals(palabraFormada) || new StringBuilder(p.getPalabra()).reverse().toString().equals(palabraFormada)) {
                    redirectAttributes.addFlashAttribute("msg", "Se ha encontrado: " + p.getPalabra());
                    if (!palabrasEncontradas.contains(p)) {
                        palabrasEncontradas.add(p);
                    }
                    encontrada = true;
                    break;
                }
            }
            if (!encontrada) {
                redirectAttributes.addFlashAttribute("msg_error", "No se ha encontrado la palabra");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("msg_error", "Error. Coordenadas inválidas. Asegúrate de usar el formato 'fila,columna'.");
        }
        return "redirect:/buscar";
    }

    /**
     * PASO 2 (GET): Muestra la página de juego en la URL /buscar.
     * Esta página mostrará el tablero y los mensajes del redirect.
     */
    @GetMapping("/buscar")
    public String mostrarJuegoEnBuscar(Model model) {
        model.addAttribute("tablero", this.pupiletrasGrid);
        // Hacemos lo mismo aquí
        Set<String> palabrasEncontradasSet = new HashSet<>();
        for (Palabra p : this.palabrasEncontradas) {
            palabrasEncontradasSet.add(p.getPalabra());
        }
        model.addAttribute("palabrasEncontradasSet", palabrasEncontradasSet);
        if (!listaPalabras.isEmpty() && palabrasEncontradas.size() == listaPalabras.size()) {
            model.addAttribute("msg_final", "¡HAS GANADO! Encontraste todas las palabras.");
        }

        return "juego";
    }


    // --- MÉTODOS AUXILIARES ---

    private void colocarPalabraEnGrid(Palabra palabra, int filas, int columnas) {
        int[][] direcciones = {{0, 1}, {0, -1}, {1, 0}, {-1, 0}, {1, 1}, {1, -1}, {-1, 1}, {-1, -1}};
        ArrayList<int[]> dirs = new ArrayList<>(Arrays.asList(direcciones));

        // Número máximo de intentos para colocar una palabra
        int intentosMaximos = 100;

        for (int i = 0; i < intentosMaximos; i++) {
            // Elegimos una dirección y un punto de partida aleatorios en CADA intento
            Collections.shuffle(dirs);
            int[] dir = dirs.get(0);
            int dx = dir[0];
            int dy = dir[1];
            int startFila = random.nextInt(filas);
            int startCol = random.nextInt(columnas);

            // Si se puede colocar, la ponemos y terminamos para esta palabra
            if (puedeColocar(palabra, startFila, startCol, dx, dy, filas, columnas)) {
                char[] letras = palabra.getPalabra().toCharArray();
                for (int j = 0; j < letras.length; j++) {
                    int filaActual = startFila + j * dx;
                    int colActual = startCol + j * dy;
                    pupiletrasGrid[filaActual][colActual] = new Letra(letras[j], palabra.getPalabra(), j);
                }
                return; // ¡Éxito! Salimos del método para esta palabra.
            }
        }
        // Si después de 100 intentos no se pudo, se omite (muy poco probable con tableros de tamaño razonable).
    }

    private boolean puedeColocar(Palabra palabra, int startFila, int startCol, int dx, int dy, int filas, int columnas) {
        int len = palabra.getLetrasCantidad();

        if (startFila + (len - 1) * dx >= filas || startFila + (len - 1) * dx < 0 ||
                startCol + (len - 1) * dy >= columnas || startCol + (len - 1) * dy < 0) {
            return false;
        }

        for (int i = 0; i < len; i++) {
            int filaActual = startFila + i * dx;
            int colActual = startCol + i * dy;
            Letra letraExistente = pupiletrasGrid[filaActual][colActual];
            if (letraExistente != null && letraExistente.getLetra() != palabra.getPalabra().charAt(i)) {
                return false;
            }
        }
        return true;
    }

    private String extraerPalabraDeCoordenadas(int f1, int c1, int f2, int c2) {
        // Primero, validamos que las coordenadas estén dentro del tablero
        if (f1 < 0 || c1 < 0 || f2 < 0 || c2 < 0 ||
                f1 >= tablero.getEjeX() || f2 >= tablero.getEjeX() ||
                c1 >= tablero.getEjeY() || c2 >= tablero.getEjeY()) {
            return ""; // Coordenadas fuera de los límites
        }

        StringBuilder sb = new StringBuilder();

        // Calculamos la diferencia en filas y columnas
        int diffFila = f2 - f1;
        int diffCol = c2 - c1;

        // Calculamos la longitud de la palabra
        // Para una línea recta o diagonal, la longitud es el máximo de las diferencias + 1
        int longitud = Math.max(Math.abs(diffFila), Math.abs(diffCol)) + 1;

        // Determinamos la dirección (paso) para filas y columnas
        // El resultado de signum es -1, 0, o 1
        int pasoFila = Integer.signum(diffFila);
        int pasoCol = Integer.signum(diffCol);

        // Verificamos si la selección es una línea recta (horizontal, vertical o diagonal perfecta)
        // Si no lo es, la longitud y las diferencias no coincidirán.
        if (Math.abs(diffFila) != Math.abs(diffCol) && diffFila != 0 && diffCol != 0) {
            return ""; // No es una línea válida
        }

        // Recorremos la selección y construimos la palabra
        for (int i = 0; i < longitud; i++) {
            int filaActual = f1 + i * pasoFila;
            int colActual = c1 + i * pasoCol;
            sb.append(pupiletrasGrid[filaActual][colActual].getLetra());
        }

        return sb.toString();
    }
}