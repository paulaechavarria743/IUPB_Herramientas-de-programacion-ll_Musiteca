import com.fasterxml.jackson.databind.ObjectMapper;
import entidades.Artista;
import entidades.Cancion;
import entidades.Musiteca;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.tree.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.io.IOException;
import java.util.List;

public class FrmMusiteca extends JFrame {

    private static final Color BG_DARK      = new Color(18,  18,  28);   // fondo principal
    private static final Color BG_PANEL     = new Color(28,  28,  42);   // paneles
    private static final Color BG_CARD      = new Color(38,  38,  56);   // tarjetas / árbol
    private static final Color ACCENT       = new Color(149,  88, 255);  // violeta
    private static final Color ACCENT2      = new Color(255,  94, 147);  // rosa
    private static final Color GREEN_PLAY   = new Color( 82, 219, 139);  // reproducir
    private static final Color ORANGE_PAUSE = new Color(255, 171,  64);  // pausar
    private static final Color RED_STOP     = new Color(255,  82,  82);  // detener
    private static final Color TEXT_PRIMARY = new Color(235, 235, 250);
    private static final Color TEXT_MUTED   = new Color(140, 140, 170);

    private List<Artista> artistas;
    private JTree         arbol;
    private JLabel        lblFoto;
    private JLabel        lblEstado;
    private JLabel        lblNombreCancion;
    private JButton       btnReproducir;
    private JButton       btnDetener;
    private JPanel        panelControles;
    private JScrollPane   scrollArbol;
    private DefaultMutableTreeNode nodoRaiz;

    public FrmMusiteca() {
        initComponents();
        cargarDatos();
    }

    private void initComponents() {
        setTitle("♫  Mi Música");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(960, 620);
        setLocationRelativeTo(null);
        setUndecorated(false);
        getContentPane().setBackground(BG_DARK);
        setLayout(new BorderLayout(0, 0));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BG_PANEL);
        header.setBorder(new EmptyBorder(14, 24, 14, 24));

        JLabel titulo = new JLabel("♫  Mi Música");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titulo.setForeground(TEXT_PRIMARY);

        JLabel subtitulo = new JLabel("Tu colección personal");
        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitulo.setForeground(TEXT_MUTED);

        JPanel headerTexto = new JPanel();
        headerTexto.setOpaque(false);
        headerTexto.setLayout(new BoxLayout(headerTexto, BoxLayout.Y_AXIS));
        headerTexto.add(titulo);
        headerTexto.add(subtitulo);

        header.add(headerTexto, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        JPanel panelIzq = new JPanel(new BorderLayout());
        panelIzq.setBackground(BG_CARD);
        panelIzq.setBorder(new EmptyBorder(0, 0, 0, 1));
        panelIzq.setPreferredSize(new Dimension(270, 0));

        JLabel lblArtistas = new JLabel("  ARTISTAS & CANCIONES");
        lblArtistas.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblArtistas.setForeground(ACCENT);
        lblArtistas.setBorder(new EmptyBorder(14, 14, 8, 0));
        panelIzq.add(lblArtistas, BorderLayout.NORTH);

        nodoRaiz = new DefaultMutableTreeNode("Artistas");
        arbol    = new JTree(new DefaultTreeModel(nodoRaiz));
        arbol.setRootVisible(false);
        arbol.setBackground(BG_CARD);
        arbol.setForeground(TEXT_PRIMARY);
        arbol.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        arbol.setRowHeight(30);
        arbol.setBorder(new EmptyBorder(0, 8, 0, 8));
        arbol.setCellRenderer(new ArbolRenderer());

        arbol.addTreeSelectionListener(e -> {
            DefaultMutableTreeNode nodo =
                    (DefaultMutableTreeNode) arbol.getLastSelectedPathComponent();
            if (nodo != null) mostrarFoto(nodo);
        });

        scrollArbol = new JScrollPane(arbol);
        scrollArbol.setBorder(BorderFactory.createEmptyBorder());
        scrollArbol.setBackground(BG_CARD);
        scrollArbol.getViewport().setBackground(BG_CARD);
        estilizarScrollBar(scrollArbol);

        panelIzq.add(scrollArbol, BorderLayout.CENTER);

        JPanel panelDer = new JPanel(new BorderLayout(0, 0));
        panelDer.setBackground(BG_DARK);

        lblFoto = new JLabel("Selecciona un artista", SwingConstants.CENTER);
        lblFoto.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblFoto.setForeground(TEXT_MUTED);
        lblFoto.setBackground(BG_DARK);
        lblFoto.setOpaque(true);

        JScrollPane scrollFoto = new JScrollPane(lblFoto);
        scrollFoto.setBorder(BorderFactory.createEmptyBorder());
        scrollFoto.getViewport().setBackground(BG_DARK);

        panelControles = new JPanel(new BorderLayout(0, 8));
        panelControles.setBackground(BG_PANEL);
        panelControles.setBorder(new EmptyBorder(16, 24, 16, 24));

        lblNombreCancion = new JLabel("Sin reproducción");
        lblNombreCancion.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblNombreCancion.setForeground(TEXT_PRIMARY);

        lblEstado = new JLabel("Selecciona una canción y presiona Reproducir");
        lblEstado.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblEstado.setForeground(TEXT_MUTED);

        JPanel panelInfo = new JPanel();
        panelInfo.setOpaque(false);
        panelInfo.setLayout(new BoxLayout(panelInfo, BoxLayout.Y_AXIS));
        panelInfo.add(lblNombreCancion);
        panelInfo.add(Box.createVerticalStrut(4));
        panelInfo.add(lblEstado);

        btnReproducir = crearBoton("▶  Reproducir", GREEN_PLAY);
        btnDetener    = crearBoton("⏹  Detener",    RED_STOP);
        btnDetener.setEnabled(false);
        btnDetener.setOpaque(false);

        btnReproducir.addActionListener(e -> manejarReproducirPausar());
        btnDetener.addActionListener(e -> {
            ReproductorAudio.detener();
            ponerEstadoDetenido();
        });

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        panelBotones.setOpaque(false);
        panelBotones.add(btnReproducir);
        panelBotones.add(btnDetener);

        panelControles.add(panelInfo,    BorderLayout.CENTER);
        panelControles.add(panelBotones, BorderLayout.EAST);

        panelDer.add(scrollFoto,    BorderLayout.CENTER);
        panelDer.add(panelControles, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                                          panelIzq, panelDer);
        split.setDividerLocation(270);
        split.setDividerSize(2);
        split.setBorder(null);
        split.setBackground(new Color(60, 60, 80));

        add(split, BorderLayout.CENTER);

        ReproductorAudio.setAlTerminar(() ->
                SwingUtilities.invokeLater(this::ponerEstadoDetenido));
    }

    private JButton crearBoton(String texto, Color color) {
        JButton btn = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                if (!isEnabled()) {
                    g2.setColor(new Color(60, 60, 80));
                } else if (getModel().isPressed()) {
                    g2.setColor(color.darker());
                } else if (getModel().isRollover()) {
                    g2.setColor(color.brighter());
                } else {
                    g2.setColor(color);
                }
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 20, 20));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setPreferredSize(new Dimension(160, 38));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private class ArbolRenderer extends DefaultTreeCellRenderer {
        @Override
        public Component getTreeCellRendererComponent(JTree tree, Object value,
                boolean selected, boolean expanded, boolean leaf, int row, boolean hasFocus) {
            super.getTreeCellRendererComponent(tree, value, selected,
                    expanded, leaf, row, hasFocus);
            setBackgroundNonSelectionColor(BG_CARD);
            setBackgroundSelectionColor(new Color(80, 50, 140));
            setBorderSelectionColor(ACCENT);
            setTextNonSelectionColor(leaf ? TEXT_MUTED : TEXT_PRIMARY);
            setTextSelectionColor(Color.WHITE);
            setFont(leaf
                    ? new Font("Segoe UI", Font.PLAIN, 13)
                    : new Font("Segoe UI", Font.BOLD,  13));
            if (!leaf) setIcon(iconoArtista());
            else       setIcon(iconoCancion());
            return this;
        }

        private Icon iconoArtista() {
            return new Icon() {
                public int getIconWidth()  { return 16; }
                public int getIconHeight() { return 16; }
                public void paintIcon(Component c, Graphics g, int x, int y) {
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                        RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(ACCENT);
                    g2.fillOval(x + 3, y, 10, 10);
                    g2.fillRoundRect(x, y + 10, 16, 6, 4, 4);
                }
            };
        }

        private Icon iconoCancion() {
            return new Icon() {
                public int getIconWidth()  { return 14; }
                public int getIconHeight() { return 14; }
                public void paintIcon(Component c, Graphics g, int x, int y) {
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                        RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(ACCENT2);
                    g2.fillOval(x, y + 8, 6, 6);
                    g2.setStroke(new BasicStroke(1.5f));
                    g2.drawLine(x + 6, y + 11, x + 6, y + 2);
                    g2.drawLine(x + 6, y + 2,  x + 13, y);
                    g2.drawLine(x + 13, y,      x + 13, y + 8);
                }
            };
        }
    }

    private void estilizarScrollBar(JScrollPane sp) {
        JScrollBar vsb = sp.getVerticalScrollBar();
        vsb.setBackground(BG_CARD);
        vsb.setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            @Override protected void configureScrollBarColors() {
                thumbColor      = new Color(80, 60, 120);
                trackColor      = BG_CARD;
            }
            @Override protected JButton createDecreaseButton(int o) { return invisibleButton(); }
            @Override protected JButton createIncreaseButton(int o) { return invisibleButton(); }
            private JButton invisibleButton() {
                JButton b = new JButton();
                b.setPreferredSize(new Dimension(0, 0));
                return b;
            }
        });
    }

    private void manejarReproducirPausar() {
        if (ReproductorAudio.isPausado()) {
            ReproductorAudio.reanudar();
            ponerEstadoReproduciendo(lblNombreCancion.getText());
            return;
        }
        if (ReproductorAudio.hayCancionActiva()) {
            ReproductorAudio.pausar();
            ponerEstadoPausado();
            return;
        }
        DefaultMutableTreeNode nodo =
                (DefaultMutableTreeNode) arbol.getLastSelectedPathComponent();
        if (nodo == null || nodo.getParent() == null ||
                nodo.getParent().getParent() != nodoRaiz) {
            JOptionPane.showMessageDialog(this,
                    "Selecciona una canción del árbol.",
                    "Sin selección", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String titulo = nodo.toString();
        String ruta   = buscarAudio(titulo);
        if (ruta != null) {
            ReproductorAudio.reproducir(ruta);
            ponerEstadoReproduciendo(titulo);
        } else {
            JOptionPane.showMessageDialog(this,
                    "No se encontró el audio para:\n" + titulo,
                    "Archivo no encontrado", JOptionPane.WARNING_MESSAGE);
        }
    }

    private String buscarAudio(String titulo) {
        for (String ext : new String[]{".mpeg", ".mp3"}) {
            String ruta = "src" + File.separator + "canciones"
                        + File.separator + titulo + ext;
            if (new File(ruta).exists()) return ruta;
        }
        return null;
    }

    private void ponerEstadoReproduciendo(String titulo) {
        lblNombreCancion.setText(titulo);
        lblEstado.setText("▶  Reproduciendo");
        lblEstado.setForeground(GREEN_PLAY);
        btnReproducir.setText("⏸  Pausar");
        btnDetener.setEnabled(true);
        btnDetener.setOpaque(false);
        panelControles.repaint();
    }

    private void ponerEstadoPausado() {
        lblEstado.setText("⏸  Pausado");
        lblEstado.setForeground(ORANGE_PAUSE);
        btnReproducir.setText("▶  Reanudar");
        panelControles.repaint();
    }

    private void ponerEstadoDetenido() {
        lblNombreCancion.setText("Sin reproducción");
        lblEstado.setText("Selecciona una canción y presiona Reproducir");
        lblEstado.setForeground(TEXT_MUTED);
        btnReproducir.setText("▶  Reproducir");
        btnDetener.setEnabled(false);
        panelControles.repaint();
    }

    private void cargarDatos() {
        try {
            String ruta = System.getProperty("user.dir")
                        + File.separator + "src"
                        + File.separator + "datos"
                        + File.separator + "Musiteca.json";
            Musiteca m = new ObjectMapper().readValue(new File(ruta), Musiteca.class);
            if (m == null || m.getArtistas() == null) return;
            artistas = m.getArtistas();
            for (Artista a : artistas) {
                DefaultMutableTreeNode nA = new DefaultMutableTreeNode(a.getNombre());
                if (a.getCanciones() != null)
                    for (Cancion c : a.getCanciones())
                        nA.add(new DefaultMutableTreeNode(c.getTitulo()));
                nodoRaiz.add(nA);
            }
            ((DefaultTreeModel) arbol.getModel()).reload();
            for (int i = 0; i < arbol.getRowCount(); i++) arbol.expandRow(i);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                    "No se pudo leer el archivo de datos.\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String obtenerNombreArtista(DefaultMutableTreeNode nodo) {
        if (nodo == null) return "";
        if (nodo.getParent() == nodoRaiz) return nodo.toString();
        if (nodo.getParent() != null && nodo.getParent().getParent() == nodoRaiz)
            return nodo.getParent().toString();
        return "";
    }

    private void mostrarFoto(DefaultMutableTreeNode nodo) {
        String nombre = obtenerNombreArtista(nodo);
        if (nombre.isEmpty()) return;
        File foto = null; String ruta = "";
        for (String ext : new String[]{".jpeg", ".jpg", ".png"}) {
            ruta = "src" + File.separator + "fotos" + File.separator + nombre + ext;
            foto = new File(ruta);
            if (foto.exists()) break;
        }
        if (foto != null && foto.exists()) {
            int w = Math.max(lblFoto.getWidth(),  500);
            int h = Math.max(lblFoto.getHeight(), 380);
            lblFoto.setIcon(new ImageIcon(
                    new ImageIcon(ruta).getImage()
                                       .getScaledInstance(w, h, Image.SCALE_SMOOTH)));
            lblFoto.setText("");
        } else {
            lblFoto.setIcon(null);
            lblFoto.setText("No hay foto para: " + nombre);
        }
    }
}