import javazoom.jl.player.advanced.AdvancedPlayer;
import javazoom.jl.player.advanced.PlaybackEvent;
import javazoom.jl.player.advanced.PlaybackListener;

import java.io.BufferedInputStream;
import java.io.FileInputStream;
import javax.swing.JFrame;
import javax.swing.JOptionPane;

public class ReproductorAudio {

    private static AdvancedPlayer reproductor;
    private static String         archivoActual  = null;
    private static int            framePausa     = 0;
    private static boolean        pausado        = false;
    private static Runnable       alTerminar     = null;


    public static void setAlTerminar(Runnable callback) {
        alTerminar = callback;
    }

    public static boolean isPausado()        { return pausado; }
    public static boolean hayCancionActiva() { return archivoActual != null; }

    public static void reproducir(String archivo) {
        cerrarReproductor();
        archivoActual = archivo;
        framePausa    = 0;
        pausado       = false;
        iniciarHilo(0);
    }

    public static void pausar() {
        if (reproductor != null && !pausado) {
            pausado = true;
            cerrarReproductor();
        }
    }

    public static void reanudar() {
        if (pausado && archivoActual != null) {
            pausado = false;
            iniciarHilo(framePausa);
        }
    }

    public static void detener() {
        pausado       = false;
        framePausa    = 0;
        archivoActual = null;
        cerrarReproductor();
    }


    private static void cerrarReproductor() {
        if (reproductor != null) {
            reproductor.close();
            reproductor = null;
        }
    }

    /**
     * Abre el archivo y reproduce desde el frame indicado.
     * @param desdeFrame  0 = desde el inicio, >0 = saltar hasta ese frame
     */
    private static void iniciarHilo(final int desdeFrame) {
        try {
            FileInputStream    fis = new FileInputStream(archivoActual);
            BufferedInputStream bis = new BufferedInputStream(fis);
            reproductor = new AdvancedPlayer(bis);

            reproductor.setPlayBackListener(new PlaybackListener() {

                @Override
                public void playbackStarted(PlaybackEvent evt) { /* no se usa */ }

                @Override
                public void playbackFinished(PlaybackEvent evt) {
                    int framesEstaVez = evt.getFrame();
                    framePausa = desdeFrame + framesEstaVez;

                    if (!pausado && archivoActual != null) {
                        archivoActual = null;
                        framePausa    = 0;
                        if (alTerminar != null) alTerminar.run();
                    }
                }
            });

        } catch (Exception e) {
            JOptionPane.showMessageDialog(new JFrame(),
                    "Error al cargar el audio:\n" + e.getMessage(),
                    "Error de audio", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Thread hilo = new Thread(() -> {
            try {
                reproductor.play(desdeFrame, Integer.MAX_VALUE);
            } catch (Exception ignored) {
            }
        });
        hilo.setDaemon(true);
        hilo.start();
    }
}