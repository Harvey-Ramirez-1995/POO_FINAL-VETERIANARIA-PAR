// SISTEMA_VETERINARIO_COMPLETO.java - CUMPLE CON TODOS LOS PUNTOS
import java.util.*;

public class SISTEMA_VETERINARIO_COMPLETO {

    // ========== INTERFACES (ABSTRACCIÓN) ==========
    public interface PoliticaCobro {
        double calcularCosto(double tarifaBase, int duracion);
    }

    public interface EstadoCita {
        void cambiarEstado(Cita cita);
        String getNombreEstado();
    }

    public interface ReglaAgendamiento {
        boolean validarCita(Cita cita, List<Cita> citasExistentes);
    }

    // ========== CLASE ABSTRACTA ==========
    public static abstract class Atencion {
        protected String id;
        protected String tipo;
        protected int duracion;
        protected double tarifaBase;
        protected Mascota mascota;

        public Atencion(String id, String tipo, int duracion, double tarifaBase, Mascota mascota) {
            this.id = id;
            this.tipo = tipo;
            this.duracion = duracion;
            this.tarifaBase = tarifaBase;
            this.mascota = mascota;
        }

        // METODO
        public final void ejecutarFlujoAtencion() {
            registrarLlegada();
            realizarEvaluacionInicial();
            realizarAtencionEspecifica();
            generarResumen();
        }

        protected abstract void realizarAtencionEspecifica();

        protected void registrarLlegada() {
            System.out.println("Registrando llegada de " + mascota.getNombre());
        }

        protected void realizarEvaluacionInicial() {
            System.out.println("Evaluación inicial de " + mascota.getNombre());
        }

        protected void generarResumen() {
            System.out.println("Generando resumen para " + mascota.getNombre());
        }

        public double getTarifaBase() { return tarifaBase; }
        public int getDuracion() { return duracion; }
        public Mascota getMascota() { return mascota; }
    }

    // ========== CLASES CONCRETAS (HERENCIA) ==========
    public static class Consulta extends Atencion {
        public Consulta(String id, int duracion, Mascota mascota) {
            super(id, "Consulta", duracion, 80.00, mascota);
        }

        @Override
        protected void realizarAtencionEspecifica() {
            System.out.println("Realizando consulta veterinaria");
        }
    }

    public static class Vacunacion extends Atencion {
        private String tipoVacuna;

        public Vacunacion(String id, int duracion, Mascota mascota, String tipoVacuna) {
            super(id, "Vacunación", duracion, calcularTarifa(tipoVacuna), mascota);
            this.tipoVacuna = tipoVacuna;
        }

        private static double calcularTarifa(String tipoVacuna) {
            switch(tipoVacuna.toLowerCase()) {
                case "rabia": return 120.00;
                case "moquillo": return 95.00;
                case "parvovirus": return 110.00;
                default: return 100.00;
            }
        }

        @Override
        protected void realizarAtencionEspecifica() {
            System.out.println("Aplicando vacuna: " + tipoVacuna);
        }
    }

    // ========== POLÍTICAS DE COBRO ==========
    public static class TarifaFija implements PoliticaCobro {
        @Override
        public double calcularCosto(double tarifaBase, int duracion) {
            return tarifaBase;
        }
    }

    public static class TarifaPorTiempo implements PoliticaCobro {
        @Override
        public double calcularCosto(double tarifaBase, int duracion) {
            return tarifaBase * (duracion / 60.0);
        }
    }

    public static class TarifaHorarioPico implements PoliticaCobro {
        private double recargo;

        public TarifaHorarioPico(double recargo) {
            this.recargo = recargo;
        }

        @Override
        public double calcularCosto(double tarifaBase, int duracion) {
            return tarifaBase * (1 + recargo);
        }
    }

    // ==========  ESTADOS CITA ==========
    public static class EstadoProgramada implements EstadoCita {
        @Override
        public void cambiarEstado(Cita cita) {
            System.out.println("Cita programada");
        }

        @Override
        public String getNombreEstado() {
            return "Programada";
        }
    }

    public static class EstadoConfirmada implements EstadoCita {
        @Override
        public void cambiarEstado(Cita cita) {
            System.out.println("Cita confirmada");
        }

        @Override
        public String getNombreEstado() {
            return "Confirmada";
        }
    }

    // ========== REGLAS DE AGENDAMIENTO ==========
    public static class ReglaDisponibilidad implements ReglaAgendamiento {
        @Override
        public boolean validarCita(Cita cita, List<Cita> citasExistentes) {
            for (Cita existente : citasExistentes) {
                if (existente.getHora().equals(cita.getHora())) {
                    return false;
                }
            }
            return true;
        }
    }

    public static class ReglaDuracionMinima implements ReglaAgendamiento {
        private int duracionMinima;

        public ReglaDuracionMinima(int duracionMinima) {
            this.duracionMinima = duracionMinima;
        }

        @Override
        public boolean validarCita(Cita cita, List<Cita> citasExistentes) {
            return cita.getAtencion().getDuracion() >= duracionMinima;
        }
    }

    // ========== CLASES BASE ==========
    public static class Cliente {
        private String id, nombre, telefono;

        public Cliente(String id, String nombre, String telefono) {
            this.id = id;
            this.nombre = nombre;
            this.telefono = telefono;
        }

        public String getNombre() { return nombre; }
        public String getInfo() { return nombre + " (Tel: " + telefono + ")"; }
    }

    public static class Mascota {
        private String id, nombre, especie;
        private Cliente duenio;

        public Mascota(String id, String nombre, String especie, Cliente duenio) {
            this.id = id;
            this.nombre = nombre;
            this.especie = especie;
            this.duenio = duenio;
        }

        public String getNombre() { return nombre; }
        public Cliente getDuenio() { return duenio; }
        public String getInfo() { return nombre + " (" + especie + ")"; }
    }

    public static class Cita {
        private String id, fecha, hora;
        private Atencion atencion;
        private EstadoCita estado;
        private PoliticaCobro politicaCobro;

        // SOBRECARGA DE CONSTRUCTORES (POLIMORFISMO)
        public Cita(String id, String fecha, String hora, Atencion atencion) {
            this.id = id;
            this.fecha = fecha;
            this.hora = hora;
            this.atencion = atencion;
            this.estado = new EstadoProgramada();
            this.politicaCobro = new TarifaFija();
        }

        public Cita(String id, String fecha, String hora, Atencion atencion, PoliticaCobro politicaCobro) {
            this(id, fecha, hora, atencion);
            this.politicaCobro = politicaCobro;
        }

        public double calcularCosto() {
            return politicaCobro.calcularCosto(atencion.getTarifaBase(), atencion.getDuracion());
        }

        public void cambiarEstado(EstadoCita nuevoEstado) {
            this.estado = nuevoEstado;
            estado.cambiarEstado(this);
        }

        public String getHora() { return hora; }
        public Atencion getAtencion() { return atencion; }
        public String getInfo() {
            return String.format("Cita %s: %s %s - %s - %s - Q%.2f",
                    id, fecha, hora, atencion.getMascota().getNombre(),
                    estado.getNombreEstado(), calcularCosto());
        }
    }

    // ========== SISTEMA PRINCIPAL ==========
    private List<Cliente> clientes = new ArrayList<>();
    private List<Mascota> mascotas = new ArrayList<>();
    private List<Cita> citas = new ArrayList<>();
    private List<ReglaAgendamiento> reglasAgendamiento = new ArrayList<>();

    public SISTEMA_VETERINARIO_COMPLETO() {
        // Agregar reglas de agendamiento
        reglasAgendamiento.add(new ReglaDisponibilidad());
        reglasAgendamiento.add(new ReglaDuracionMinima(30));
    }

    public boolean agendarCita(Cita cita) {
        // VALIDAR REGLAS
        for (ReglaAgendamiento regla : reglasAgendamiento) {
            if (!regla.validarCita(cita, citas)) {
                System.out.println("❌ No cumple reglas de agendamiento");
                return false;
            }
        }

        citas.add(cita);
        System.out.println("✅ Cita agendada: " + cita.getInfo());
        return true;
    }

    public void mostrarResumenes() {
        System.out.println("\n=== RESUMENES DE ATENCIÓN ===");
        for (Cita cita : citas) {
            System.out.println(cita.getInfo());
        }
    }

    // ========== MÉTODO iA ==========
    public void saludoIA() {
        System.out.println("Hola, soy la IA VetAssist - Sistema en Quetzales");
    }

    // ========== MÉTODO PRINCIPAL ==========
    public static void main(String[] args) {
        SISTEMA_VETERINARIO_COMPLETO sistema = new SISTEMA_VETERINARIO_COMPLETO();

        // SALUDO IA
        sistema.saludoIA();

        // CREAR CLIENTES Y MASCOTAS
        Cliente cliente1 = new Cliente("C001", "Juan Pérez", "5555-1234");
        Cliente cliente2 = new Cliente("C002", "María García", "5555-5678");

        Mascota mascota1 = new Mascota("M001", "Firulais", "Perro", cliente1);
        Mascota mascota2 = new Mascota("M002", "Michi", "Gato", cliente2);

        // CREAR ATENCIONES
        Atencion consulta = new Consulta("A001", 45, mascota1);
        Atencion vacunacion = new Vacunacion("A002", 30, mascota2, "Rabia");

        // CREAR CITAS CON DIFERENTES POLÍTICAS DE COBRO
        Cita cita1 = new Cita("CITA1", "2024-06-15", "10:00", consulta, new TarifaFija());
        Cita cita2 = new Cita("CITA2", "2024-06-15", "11:00", vacunacion, new TarifaPorTiempo());

        // AGENDAR CITAS
        sistema.agendarCita(cita1);
        sistema.agendarCita(cita2);

        // CAMBIAR ESTADOS
        cita1.cambiarEstado(new EstadoConfirmada());

        // EJECUTAR FLUJOS (TEMPLATE METHOD)
        System.out.println("\n=== EJECUTANDO ATENCIONES ===");
        consulta.ejecutarFlujoAtencion();
        System.out.println("---");
        vacunacion.ejecutarFlujoAtencion();

        // MOSTRAR RESUMENES
        sistema.mostrarResumenes();
    }
}