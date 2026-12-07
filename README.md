# Big Data Analysis Projects

Coursework for a Big Data Analysis course (CCDS-321), covering Hadoop MapReduce, Apache Spark, and recommendation systems.

**Author:** Asim Alharshni

## Contents

| Folder | Topic | Highlights |
|---|---|---|
| [`hadoop-mapreduce/`](hadoop-mapreduce) | Hadoop MapReduce jobs in Java | Synthetic dataset generator, map-only filter job, MapReduce job with a custom `Writable` and a combiner |
| [`spark/`](spark) | Apache Spark (Scala shell) | RDD transformations, filtering, aggregation with `reduceByKey` |
| [`presentation/`](presentation) | Recommendation systems with Spark | Collaborative filtering, content-based and hybrid models, Spark MLlib ALS |

## Hadoop MapReduce

- **`DatasetGenerator.java`**: generates `Buyers.txt` (10,000 buyers) and `Purchases.txt` (1,000,000 purchases) with random data.
- **`AgeFilterJob.java`**: map-only job that keeps buyers aged 20 to 50.
- **`PurchaseStatsJob.java`**: counts purchases and sums spending per buyer, using a custom `CountSumWritable` and a combiner.
- **`Report.docx`**: full walkthrough with commands and screenshots.

```bash
# generate the datasets
javac DatasetGenerator.java && java DatasetGenerator

# upload to HDFS
hdfs dfs -mkdir -p /user/hadoop/input
hdfs dfs -put Buyers.txt Purchases.txt /user/hadoop/input/

# build and run a job
export HADOOP_CLASSPATH=$(hadoop classpath)
javac -classpath $HADOOP_CLASSPATH AgeFilterJob.java
jar -cvf agefilter.jar *.class
hadoop jar agefilter.jar AgeFilterJob /user/hadoop/input/Buyers.txt /user/hadoop/output/age_filter
```

The generated datasets are not included in the repo (the purchases file is about 19 MB). Run `DatasetGenerator` to recreate them.

## Spark

`Spark_report.pdf` covers Spark tasks run in the Spark shell on `employeesDataSet.txt`:

- parse records into tuples (first name, last name, birth year, gender, salary)
- select employees older than 33, find the oldest female, and count employees by gender
- compute the average salary and list employees earning under 10,000
- group numbers into ranges and compute per-range averages
- compute the average length of words that start with each vowel
