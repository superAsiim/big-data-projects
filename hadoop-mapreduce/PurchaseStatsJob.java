import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.Path;
import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Job;
import org.apache.hadoop.mapreduce.Mapper;
import org.apache.hadoop.mapreduce.Reducer;
import org.apache.hadoop.mapreduce.lib.input.FileInputFormat;
import org.apache.hadoop.mapreduce.lib.output.FileOutputFormat;
import java.io.IOException;

public class PurchaseStatsJob {
    
    // Custom Writable to hold count and sum
    public static class CountSumWritable implements org.apache.hadoop.io.Writable {
        private IntWritable count;
        private org.apache.hadoop.io.FloatWritable sum;
        
        public CountSumWritable() {
            this.count = new IntWritable(0);
            this.sum = new org.apache.hadoop.io.FloatWritable(0.0f);
        }
        
        public CountSumWritable(int count, float sum) {
            this.count = new IntWritable(count);
            this.sum = new org.apache.hadoop.io.FloatWritable(sum);
        }
        
        public void set(int count, float sum) {
            this.count.set(count);
            this.sum.set(sum);
        }
        
        public int getCount() { return count.get(); }
        public float getSum() { return sum.get(); }
        
        @Override
        public void write(java.io.DataOutput out) throws IOException {
            count.write(out);
            sum.write(out);
        }
        
        @Override
        public void readFields(java.io.DataInput in) throws IOException {
            count.readFields(in);
            sum.readFields(in);
        }
        
        @Override
        public String toString() {
            return count.get() + "," + String.format("%.2f", sum.get());
        }
    }
    
    // Mapper Class
    public static class PurchaseMapper extends Mapper<Object, Text, IntWritable, CountSumWritable> {
        
        @Override
        public void map(Object key, Text value, Context context) 
                throws IOException, InterruptedException {
            
            // Parse the Purchases record: purchID,BuyerID,purchPrice,purchNumItems
            String line = value.toString();
            String[] fields = line.split(",");
            
            if (fields.length >= 4) {
                try {
                    int buyerID = Integer.parseInt(fields[1]);
                    float purchPrice = Float.parseFloat(fields[2]);
                    
                    // Emit: (BuyerID, (count=1, sum=purchPrice))
                    IntWritable outputKey = new IntWritable(buyerID);
                    CountSumWritable outputValue = new CountSumWritable(1, purchPrice);
                    
                    context.write(outputKey, outputValue);
                } catch (NumberFormatException e) {
                    System.err.println("Skipping malformed record: " + line);
                }
            }
        }
    }
    
    // Combiner Class (same as Reducer for this aggregation)
    public static class PurchaseCombiner extends Reducer<IntWritable, CountSumWritable, IntWritable, CountSumWritable> {
        
        @Override
        public void reduce(IntWritable key, Iterable<CountSumWritable> values, Context context)
                throws IOException, InterruptedException {
            
            int totalCount = 0;
            float totalSum = 0.0f;
            
            // Aggregate partial results from mappers
            for (CountSumWritable val : values) {
                totalCount += val.getCount();
                totalSum += val.getSum();
            }
            
            // Emit aggregated result
            context.write(key, new CountSumWritable(totalCount, totalSum));
        }
    }
    
    // Reducer Class
    public static class PurchaseReducer extends Reducer<IntWritable, CountSumWritable, IntWritable, Text> {
        
        @Override
        public void reduce(IntWritable key, Iterable<CountSumWritable> values, Context context)
                throws IOException, InterruptedException {
            
            int totalCount = 0;
            float totalSum = 0.0f;
            
            // Aggregate all values for this buyer
            for (CountSumWritable val : values) {
                totalCount += val.getCount();
                totalSum += val.getSum();
            }
            
            // Output: BuyerID, numPurchases, sumPrices
            String output = totalCount + "," + String.format("%.2f", totalSum);
            context.write(key, new Text(output));
        }
    }
    
    public static void main(String[] args) throws Exception {
        if (args.length != 2) {
            System.err.println("Usage: PurchaseStatsJob <input path> <output path>");
            System.exit(-1);
        }
        
        Configuration conf = new Configuration();
        Job job = Job.getInstance(conf, "Purchase Statistics Job with Combiner");
        
        job.setJarByClass(PurchaseStatsJob.class);
        
        // Set Mapper
        job.setMapperClass(PurchaseMapper.class);
        job.setMapOutputKeyClass(IntWritable.class);
        job.setMapOutputValueClass(CountSumWritable.class);
        
        // Set Combiner (REQUIRED for 0.5 marks)
        job.setCombinerClass(PurchaseCombiner.class);
        
        // Set Reducer
        job.setReducerClass(PurchaseReducer.class);
        job.setOutputKeyClass(IntWritable.class);
        job.setOutputValueClass(Text.class);
        
        FileInputFormat.addInputPath(job, new Path(args[0]));
        FileOutputFormat.setOutputPath(job, new Path(args[1]));
        
        System.exit(job.waitForCompletion(true) ? 0 : 1);
    }
}
