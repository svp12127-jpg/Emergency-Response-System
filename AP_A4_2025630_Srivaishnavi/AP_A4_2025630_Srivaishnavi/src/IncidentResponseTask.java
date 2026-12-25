import dispatch.DispatchManager;
import javax.swing.SwingUtilities;
import java.util.function.Consumer;


public class IncidentResponseTask implements Runnable {
    private final DispatchManager manager;
    private final String incidentId;
    private final long delayMs;
    private final Consumer<Boolean> onComplete;

    public IncidentResponseTask(
            DispatchManager manager,
            String incidentId,
            long delayMs,
            Consumer<Boolean> onComplete) {

        if (manager == null || incidentId == null || incidentId.trim().isEmpty()|| onComplete == null || delayMs < 0) {
            throw new IllegalArgumentException("Invalid response task arguments.");
        }
        this.manager = manager;
        this.incidentId = incidentId;
        this.delayMs = delayMs;
        this.onComplete = onComplete;
    }

    @Override
    public void run(){
        boolean resolved=false;
        try{
            Thread.sleep(delayMs);
            manager.resolveIncident(incidentId);
            resolved = true;
        }catch(InterruptedException e){
            Thread.currentThread().interrupt();
            System.out.println("Response simulation interrupted for " + incidentId);
        }catch(Exception e){
            System.out.println("Resolution failed for " + incidentId + ": " + e.getMessage());
        }
        boolean result=resolved;
        SwingUtilities.invokeLater(() -> onComplete.accept(result));
    }
}