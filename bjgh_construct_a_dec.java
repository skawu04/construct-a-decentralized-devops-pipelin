import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import org.apache.commons.io.FileUtils;
import org.apache.commons.io.filefilter.TrueFileFilter;
import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.lib.ObjectId;
import org.eclipse.jgit.lib.ObjectLoader;
import org.eclipse.jgit.lib.Repository;
import org.eclipse.jgit.revwalk.RevCommit;
import org.eclipse.jgit.revwalk.RevWalk;
import org.eclipse.jgit.storage.file.FileRepositoryBuilder;
import org.json.JSONObject;

public class BJGH_Construct_A_Dec {

    private static final String REPO_DIR = "/path/to/repo";
    private static final String PIPELINE_FILE = "pipeline.json";

    private Lock lock = new ReentrantLock();

    public static void main(String[] args) {
        BJGH_Construct_A_Dec analyzer = new BJGH_Construct_A_Dec();
        analyzer.run();
    }

    public void run() {
        try (Repository repository = new FileRepositoryBuilder().setGitDir(new File(REPO_DIR)).build()) {
            Git git = new Git(repository);
            ObjectId lastCommitId = git.getRepository().resolve("HEAD");
            RevWalk revWalk = new RevWalk(repository);
            RevCommit lastCommit = revWalk.parseCommit(lastCommitId);

            List<String> fileNames = new ArrayList<>();
            git.log().add(lastCommit).call().forEach/rc -> {
                RevCommit commit = rc.getCommit();
                ObjectId treeId = commit.getTree().getId();
                ObjectLoader treeLoader = repository.open(treeId);
                fileNames.addAll(getFilesInTree(treeLoader, ""));
            });

            List<String> pipelineFiles = new ArrayList<>();
            for (String file : fileNames) {
                if (file.endsWith(PIPELINE_FILE)) {
                    pipelineFiles.add(file);
                }
            }

            for (String pipelineFile : pipelineFiles) {
                JSONObject pipelineConfig = new JSONObject(FileUtils.readFileToString(new File(REPO_DIR + "/" + pipelineFile)));
                // Analyze pipeline configuration
                analyzePipeline(pipelineConfig);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void analyzePipeline(JSONObject pipelineConfig) {
        // Implement pipeline analysis logic here
        System.out.println("Analyzing pipeline: " + pipelineConfig.toString());
    }

    private List<String> getFilesInTree(ObjectLoader treeLoader, String path) {
        List<String> files = new ArrayList<>();
        for (ObjectLoader.Entry entry : treeLoader) {
            if (entry.getType() == ObjectLoader.TYPE_TREE) {
                files.addAll(getFilesInTree(repository.open(entry.getId()), path + entry.getName() + "/"));
            } else if (entry.getType() == ObjectLoader.TYPE_BLOB) {
                files.add(path + entry.getName());
            }
        }
        return files;
    }
}