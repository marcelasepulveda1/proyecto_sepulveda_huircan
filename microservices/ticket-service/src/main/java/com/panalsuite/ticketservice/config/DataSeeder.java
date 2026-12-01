package com.panalsuite.ticketservice.config;

import com.panalsuite.ticketservice.model.Category;
import com.panalsuite.ticketservice.model.HistoryEntry;
import com.panalsuite.ticketservice.model.Priority;
import com.panalsuite.ticketservice.model.Ticket;
import com.panalsuite.ticketservice.model.TicketStatus;
import com.panalsuite.ticketservice.repository.TicketRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

/** Loads 120 demo tickets the first time the service starts (only if the table is empty). */
@Component
public class DataSeeder implements CommandLineRunner {

    static final int TICKET_COUNT = 120;

    private static final long HOUR = 60L * 60 * 1000;

    private static final List<String> BRANCHES = List.of(
            "Sucursal Alameda", "Sucursal Providencia", "Sucursal Maipú", "Sucursal Ñuñoa", "Bodega Central");

    private static final Map<Category, String> TEAMS = Map.of(
            Category.STORE, "Equipo Tiendas",
            Category.PHARMACY, "Equipo Farmacia",
            Category.SUPPLIER, "Compras y Abastecimiento",
            Category.INFRASTRUCTURE, "Mantención",
            Category.INTERNAL_SUPPORT, "Mesa de Ayuda TI");

    /** Title and description pairs for each category. */
    private static final Map<Category, List<String[]>> SAMPLES = Map.of(
            Category.STORE, List.of(
                    new String[]{"Caja no imprime boletas", "La impresora térmica de la caja no responde desde la apertura. Ya se revisó el papel y el cable."},
                    new String[]{"Lector de códigos falla", "El lector de códigos de barra no reconoce algunos productos y hay que digitarlos a mano."},
                    new String[]{"Precio mal cargado en góndola", "El precio de la góndola no coincide con el de la caja y los clientes reclaman."},
                    new String[]{"Datáfono sin conexión", "El datáfono pierde la conexión cada pocos minutos y no se pueden recibir pagos con tarjeta."},
                    new String[]{"Falta cambio en caja", "La caja se quedó sin monedas para dar vuelto durante la tarde."}),
            Category.PHARMACY, List.of(
                    new String[]{"Refrigerador de vacunas con alarma", "El refrigerador de vacunas marca una temperatura sobre el rango permitido."},
                    new String[]{"Receta electrónica no carga", "El sistema no muestra las recetas electrónicas de los pacientes."},
                    new String[]{"Stock de medicamento agotado", "Se agotó un medicamento de alta rotación y hay clientes esperando."},
                    new String[]{"Error en sistema de despacho", "Los pedidos de despacho a domicilio quedan pendientes y no se envían."},
                    new String[]{"Vencimiento de lote próximo", "Hay un lote de medicamentos que vence esta semana y hay que retirarlo."}),
            Category.SUPPLIER, List.of(
                    new String[]{"Pedido llegó incompleto", "El proveedor entregó menos cajas de las indicadas en la guía de despacho."},
                    new String[]{"Proveedor no confirma entrega", "El proveedor no ha confirmado la fecha de entrega del pedido semanal."},
                    new String[]{"Productos dañados en recepción", "Llegaron productos con el embalaje dañado y no se pueden vender."},
                    new String[]{"Factura con monto incorrecto", "La factura del proveedor no coincide con la orden de compra."},
                    new String[]{"Solicitud de nuevo producto", "Se necesita incorporar un producto que los clientes piden con frecuencia."}),
            Category.INFRASTRUCTURE, List.of(
                    new String[]{"Aire acondicionado sin funcionar", "El aire acondicionado no enfría y la temperatura dentro del local es alta."},
                    new String[]{"Filtración en el techo", "Cae agua desde el techo cerca de la entrada cuando llueve."},
                    new String[]{"Luminaria apagada", "Hay tubos fluorescentes apagados en el pasillo principal."},
                    new String[]{"Puerta automática trabada", "La puerta automática de la entrada no abre por completo."},
                    new String[]{"Baño de personal fuera de servicio", "El estanque del baño del personal pierde agua constantemente."}),
            Category.INTERNAL_SUPPORT, List.of(
                    new String[]{"Computador no enciende", "El computador de la oficina de la sucursal no enciende desde la mañana."},
                    new String[]{"Sin acceso al correo", "Un trabajador no puede iniciar sesión en su correo corporativo."},
                    new String[]{"Internet lento en sucursal", "La conexión a internet está muy lenta y el sistema de ventas se demora."},
                    new String[]{"Impresora de oficina atascada", "La impresora láser de la oficina se atasca con cada hoja."},
                    new String[]{"Crear usuario para trabajador nuevo", "Ingresó una persona nueva y necesita usuario para el sistema de ventas."})
    );

    private final TicketRepository ticketRepository;

    public DataSeeder(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    @Override
    public void run(String... args) {
        if (ticketRepository.count() > 0) {
            return;
        }
        ticketRepository.saveAll(buildTickets(System.currentTimeMillis()));
    }

    /** Builds the demo tickets. The fixed seed makes the data the same every time. */
    static List<Ticket> buildTickets(long now) {
        Random random = new Random(42);
        Category[] categories = Category.values();
        Priority[] priorities = Priority.values();
        TicketStatus[] statuses = TicketStatus.values();
        List<Ticket> tickets = new ArrayList<>();

        for (int i = 0; i < TICKET_COUNT; i++) {
            Category category = categories[i % categories.length];
            String[] sample = SAMPLES.get(category).get((i / categories.length) % 5);
            String branch = BRANCHES.get(random.nextInt(BRANCHES.size()));
            TicketStatus status = statuses[random.nextInt(statuses.length)];
            long createdAt = now - (long) (random.nextInt(30 * 24) + 1) * HOUR;

            Ticket ticket = new Ticket();
            ticket.setId("PS-" + (1001 + i));
            ticket.setTitle(sample[0]);
            ticket.setDescription(sample[1] + " (" + branch + ")");
            ticket.setCategory(category);
            ticket.setPriority(priorities[random.nextInt(priorities.length)]);
            ticket.setStatus(status);
            ticket.setBranch(branch);
            ticket.setRequesterEmail("solicitante@panalsuite.test");
            ticket.setRequesterName("Camila Rojas");
            ticket.setResolverTeam(TEAMS.get(category));
            ticket.setCreatedAt(createdAt);

            boolean secondResolver = random.nextBoolean();
            String resolverName = secondResolver ? "Valentina Soto" : "Diego Fuentes";
            if (status != TicketStatus.OPEN) {
                ticket.setAssigneeEmail(secondResolver ? "resolutor2@panalsuite.test" : "resolutor@panalsuite.test");
                ticket.setAssigneeName(resolverName);
            }

            // History: one entry per step from OPEN up to the current status
            List<HistoryEntry> history = new ArrayList<>();
            history.add(new HistoryEntry(null, TicketStatus.OPEN, "Camila Rojas", createdAt));
            long changedAt = createdAt;
            for (int step = 1; step <= status.ordinal(); step++) {
                changedAt += (random.nextInt(12) + 1) * HOUR;
                history.add(new HistoryEntry(statuses[step - 1], statuses[step], resolverName, changedAt));
            }
            ticket.setHistory(history);
            ticket.setUpdatedAt(Math.min(changedAt, now));
            tickets.add(ticket);
        }
        return tickets;
    }
}
