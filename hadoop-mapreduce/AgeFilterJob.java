import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.Path;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Job;
import org.apache.hadoop.mapreduce.Mapper;
import org.apache.hadoop.mapreduce.lib.input.FileInputFormat;
import org.apache.hadoop.mapreduce.lib.output.FileOutputFormat;
import java.io.IOException;

public class AgeFilterJob {
    
    // Mapper Class - No Reducer needed (Map-Only Job)
    public static class AgeFilterMapper extends Mapper<Object, Text, Text, Text> {
        
        @Override
        public void map(Object key, Text value, Context context) 
                throws IOException, InterruptedException {
            
            // Parse the input line (CSV format)
            String line = value.toString();
            String[] fields = line.split(",");
            
            // Check if we have valid data
            if (fields.length >= 5) {
                try {
                    String buyerID = fields[0];
                    String buyerName = fields[1];
                    int buyerAge = Integer.parseInt(fields[2]);
                    String buyerGender = fields[3];
                    String buyerSalary = fields[4];
                    
                    // Filter: Age between 20 and 50 (inclusive)
                    if (buyerAge >= 20 && buyerAge <= 50) {
                        // Output the entire buyer record
                        Text outputKey = new Text(buyerID);
                        Text outputValue = new Text(buyerName + "," + buyerAge + "," + 
                                                   buyerGender + "," + buyerSalary);
                        context.write(outputKey, outputValue);
                    }
                } catch (NumberFormatException e) {
                    // Skip malformed records
                    System.err.println("Skipping malformed record: " + line);
                }
            }
        }
    }
    
    public static void main(String[] args) throws Exception {
        if (args.length != 2) {
            System.err.println("Usage: AgeFilterJob <input path> <output path>");
            System.exit(-1);
        }
        
        Configuration conf = new Configuration();
        Job job = Job.getInstance(conf, "Age Filter Job (20-50)");
        
        job.setJarByClass(AgeFilterJob.class);
        job.setMapperClass(AgeFilterMapper.class);
        
        // Map-Only Job - No Reducer
        job.setNumReduceTasks(0);
        
        job.setOutputKeyClass(Text.class);
        job.setOutputValueClass(Text.class);
        
        FileInputFormat.addInputPath(job, new Path(args[0]));
        FileOutputFormat.setOutputPath(job, new Path(args[1]));
        
        System.exit(job.waitForCompletion(true) ? 0 : 1);
    }
}
