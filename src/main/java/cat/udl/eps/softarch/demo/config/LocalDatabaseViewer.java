package cat.udl.eps.softarch.demo.config;

import jakarta.persistence.EntityManager;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.GraphicsEnvironment;
import java.util.List;

/** Optional local desktop view. Never opens a network port or selects credentials. */
@Component
@Profile("local & !flyio & !postgres & !test")
@ConditionalOnProperty(name = "vibecheck.viewer", havingValue = "true")
class LocalDatabaseViewer {
    record View(String name, String columns, String query) {}

    static final List<View> VIEWS = List.of(
            new View("Users", "Username,Name,Email,Admin,Suspended",
                    "select u.id, u.fullName, u.email, u.admin, u.suspended from User u order by u.id"),
            new View("Events", "ID,Title,Creator,Category,Subcategory,Date,Capacity",
                    "select e.id, e.title, e.creator.id, s.category.name, s.name, e.dateTime, e.maxParticipants "
                            + "from Event e left join e.subcategory s order by e.id"),
            new View("Participants", "Event ID,Title,Username",
                    "select e.id, e.title, p.id from Event e join e.participants p order by e.id, p.id"),
            new View("Comments", "ID,Event ID,Author,Comment,Created",
                    "select c.id, c.event.id, c.author.id, c.content, c.created from Comment c order by c.id"),
            new View("Reports", "ID,Reporter,Event ID,Comment ID,Created",
                    "select r.id, r.reporter.id, r.event.id, r.comment.id, r.created from Report r order by r.id"),
            new View("Categories", "ID,Category,Subcategory",
                    "select s.id, s.category.name, s.name from Subcategory s order by s.category.name, s.name")
    );

    private final EntityManager database;

    LocalDatabaseViewer(EntityManager database) {
        this.database = database;
    }

    @EventListener(ApplicationReadyEvent.class)
    void open() {
        if (!GraphicsEnvironment.isHeadless()) {
            SwingUtilities.invokeLater(this::showWindow);
        }
    }

    private void showWindow() {
        JFrame frame = new JFrame("VibeCheck | Local database (read only)");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        JTabbedPane tabs = new JTabbedPane();
        for (View view : VIEWS) {
            tabs.addTab(view.name(), new JScrollPane());
        }
        JButton refresh = new JButton("Refresh");
        JLabel status = new JLabel();
        Runnable load = () -> {
            int index = tabs.getSelectedIndex();
            View view = VIEWS.get(index);
            var rows = database.createQuery(view.query(), Object[].class).getResultList();
            var model = new DefaultTableModel(view.columns().split(","), 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            rows.forEach(model::addRow);
            JTable table = new JTable(model);
            var renderer = new javax.swing.table.DefaultTableCellRenderer();
            renderer.putClientProperty("html.disable", true);
            table.setDefaultRenderer(Object.class, renderer);
            table.setAutoCreateRowSorter(true);
            table.setRowHeight(26);
            ((JScrollPane) tabs.getComponentAt(index)).setViewportView(table);
            status.setText("  " + rows.size() + " rows");
        };
        refresh.addActionListener(event -> load.run());
        tabs.addChangeListener(event -> load.run());
        JPanel controls = new JPanel(new BorderLayout());
        controls.add(status, BorderLayout.WEST);
        controls.add(refresh, BorderLayout.EAST);
        frame.add(controls, BorderLayout.NORTH);
        frame.add(tabs);
        frame.setSize(1100, 550);
        frame.setLocationByPlatform(true);
        load.run();
        frame.setVisible(true);
    }
}
