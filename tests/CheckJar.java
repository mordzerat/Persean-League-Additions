import com.fs.starfarer.api.BaseModPlugin;
import com.fs.starfarer.api.mission.MissionDefinitionPlugin;
import java.nio.file.Path;
import java.util.jar.JarFile;

public final class CheckJar {
    public static void main(String[] args) throws Exception {
        Path path = Path.of(args[0]).toRealPath();
        int count = 0, missions = 0;
        try (JarFile jar = new JarFile(path.toFile())) {
            for (var entry : jar.stream().filter(e -> e.getName().endsWith(".class")).toList()) {
                String name = entry.getName().replace('/', '.').replaceFirst("\\.class$", "");
                Class<?> type = Class.forName(name, false, CheckJar.class.getClassLoader());
                var location = Path.of(type.getProtectionDomain().getCodeSource().getLocation().toURI());
                if (!location.toRealPath().equals(path)) throw new AssertionError("Wrong class source for " + name);
                if (name.endsWith(".MissionDefinition")) {
                    MissionDefinitionPlugin.class.cast(type.getConstructor().newInstance());
                    missions++;
                }
                count++;
            }
        }
        BaseModPlugin plugin = new data.scripts.PersLeagueAdditionsPlugin();
        if (missions != 15) throw new AssertionError("Unexpected mission count " + missions);
        System.out.println("PASS " + count + " packaged classes, " + missions + " missions, " + plugin.getClass().getName());
    }
}
