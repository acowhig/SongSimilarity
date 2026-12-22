# SongSimilarity

SongSimilarity is a Java recommender-system prototype that analyzes a CSV of song ratings. It filters uncooperative users, normalizes ratings, calculates similarity, predicts missing ratings, groups songs with K-Means clustering, and builds recommendations or playlists.

## Features

### Existing analysis modes

- **Default mode:** Calculate the count, mean, and standard deviation for each song.
- **`-a`:** Filter uncooperative users and export the cleaned user-by-song rating matrix.
- **`-u`:** Normalize ratings and generate a pairwise song similarity table using Euclidean distance.
- **`-p`:** Predict missing song ratings using user similarity and collaborative filtering.

### K-Means recommendations

- **`-r`:** Select one or more songs and use K-Means clustering to find recommendations from the selected songs' clusters.
- Missing ratings are filled before clustering.
- Songs from the user's selections are excluded from the recommendation output.
- Recommendations are written as `user choice,recommendation` CSV rows.

### Playlist construction

- **`-s`:** Select a playlist size `k` and provide one or more liked songs.
- K-Means clustering creates clusters around the first `k` liked songs.
- The playlist builder removes liked songs and limits the result to at most 20 songs.
- The output is a single-column CSV playlist.

## Input format

The input must be a CSV containing a header and three columns:

- `song`
- `user`
- `rating`

Example:

```csv
song,user,rating
SongA,Alice,5
SongA,Bob,3
SongB,Alice,4
SongB,Charlie,2
```

The reader skips the header row, requires exactly three fields per row, and accepts integer ratings from 1 through 5.

## Usage

The application entry point is `Main`. Run it through Gradle:

```bash
gradle run --args="<input.csv> <output.csv> [flag] [options...]"
```

Available modes:

| Arguments | Output |
|---|---|
| `input.csv output.csv` | Song statistics |
| `input.csv output.csv -a` | Cleaned user-song rating matrix |
| `input.csv output.csv -u` | Pairwise song similarity table |
| `input.csv output.csv -p` | Predicted missing ratings |
| `input.csv output.csv -r <SongA> [SongB...]` | Song recommendations |
| `input.csv output.csv -s <k> <SongA> [SongB...]` | Playlist |

Examples:

```bash
gradle run --args="ratings.csv song_summary.csv"
gradle run --args="ratings.csv filtered_ratings.csv -a"
gradle run --args="ratings.csv song_similarity.csv -u"
gradle run --args="ratings.csv predicted_ratings.csv -p"
gradle run --args="ratings.csv recommendations.csv -r SongA SongB"
gradle run --args="ratings.csv playlist.csv -s 3 SongA SongB SongC"
```

For recommendation mode, include at least one known song name. For playlist mode, `k` must be positive and the liked-song list must contain at least `k` unique songs.

## Build and test

This project uses Gradle and Java. Apache Commons CSV and Commons Math provide CSV processing and supporting mathematical functionality.

```bash
gradle build
gradle test
gradle jacocoTestReport
gradle javadoc
```

The build compiles to Java 17 bytecode and uses JaCoCo `0.8.14` for coverage reporting. The HTML coverage report is generated under `build/jacocoHtml/`.

To create a runnable distribution or JAR:

```bash
gradle assemble
gradle installDist
gradle jar
```

The project does not require installing Apache Commons manually: Gradle resolves these dependencies from Maven Central.

## Project structure

```text
src/
  main/java/
    Main.java
    CsvReader.java
    CsvWriter.java
    Rating.java
    RatingMatrix.java
    UserFilter.java
    Normalizer.java
    FillMissingRatings.java
    EuclideanSimilarity.java
    SimilarityTable.java
    RatingPrediction.java
    SongSummary.java
    SongProfile.java
    UserProfile.java
    StatisticsCalculator.java
    Cluster.java
    KMeansClustering.java
    BuildPlaylist.java
  test/java/
    JUnit test classes

build.gradle
README.md
```

## Output formats

### Song statistics

```csv
song,number of ratings,mean,standard deviation
SongA,12,3.8,1.1
```

### Cleaned user-song matrix

```csv
username,song,rating
Alice,SongA,5
Alice,SongB,4
Bob,SongA,3
Bob,SongB,NaN
```

### Similarity table

```csv
name1,name2,similarity
SongA,SongB,0.84
```

### Predicted ratings

```csv
song,user,predicted rating
SongC,Bob,4
```

### Recommendations

```csv
user choice,recommendation
SongA,SongC
SongA,SongD
```

### Playlist

```csv
SongC
SongD
SongF
```

## UML class diagram

```mermaid
classDiagram
    direction LR

    class Main
    class CsvReader
    class CsvWriter
    class Rating
    class RatingMatrix
    class SongSummary
    class StatisticsCalculator

    class SimilarityComparable {
        <<interface>>
        +getId() String
        +size() int
        +getValue(index) double
    }

    class SongProfile
    class UserProfile
    class EuclideanSimilarity
    class SimilarityTable~T~
    class RatingPrediction

    class Cluster
    class KMeansClustering
    class BuildPlaylist
    class FillMissingRatings
    class Normalizer
    class UserFilter

    Main --> CsvReader : reads ratings
    Main --> CsvWriter : writes output
    Main --> RatingMatrix : builds matrix
    Main --> SimilarityTable : creates similarity
    Main --> RatingPrediction : predicts ratings
    Main --> KMeansClustering : clusters songs
    Main --> BuildPlaylist : builds playlist
    Main --> FillMissingRatings : fills missing ratings
    Main --> Normalizer : normalizes ratings
    Main --> UserFilter : filters users

    CsvReader --> Rating : creates
    CsvWriter --> RatingMatrix : writes
    CsvWriter --> SimilarityTable : writes
    CsvWriter --> RatingPrediction : writes
    CsvWriter --> Cluster : writes recommendations

    RatingMatrix --> SongProfile : creates
    RatingMatrix --> UserProfile : creates
    RatingMatrix --> RatingPrediction : supplies ratings

    SongProfile ..|> SimilarityComparable : implements
    UserProfile ..|> SimilarityComparable : implements

    EuclideanSimilarity --> SimilarityComparable : compares
    SimilarityTable~T~ o-- "0..*" SimilarityComparable : contains
    SimilarityTable~T~ --> EuclideanSimilarity : uses
    RatingPrediction --> RatingMatrix : reads
    RatingPrediction --> SimilarityTable~UserProfile~ : reads similarity

    KMeansClustering o-- "0..*" SongProfile : clusters
    KMeansClustering *-- "0..*" Cluster : creates
    Cluster o-- "0..*" SongProfile : contains
    BuildPlaylist --> Cluster : selects songs
    BuildPlaylist --> SongProfile : scores candidates

    StatisticsCalculator --> SongSummary : supports
```

## Implementation notes

- Users are removed if their ratings do not show meaningful variation before similarity analysis.
- Z-score normalization is used for similarity and clustering operations.
- Missing ratings are predicted or filled before clustering and playlist generation.
- Euclidean similarity is used for pairwise song and user comparisons.
- K-Means groups songs using selected songs as initial centroids.
- Prediction and playlist values are kept within the valid rating range.
- Commons CSV handles CSV parsing and writing.

This repository is a recommender-system prototype for exploring collaborative filtering, clustering, recommendations, and playlist construction.
