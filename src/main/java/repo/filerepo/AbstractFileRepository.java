package repo.filerepo;

import domain.Entity;
import domain.validator.Validator;
import exception.RepoException;
import exception.ValidationException;
import repo.InMemoryRepository;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public abstract class AbstractFileRepository<ID, E extends Entity<ID>> extends InMemoryRepository<ID, E> {

    private final String fileName;

    public AbstractFileRepository(Validator<E> valid, String fileName){
        super(valid);
        this.fileName = fileName;
        loadData();
    }

    /**
     * Converts a line from the file into an entity
     * @param line - the line from the file to convert
     * @return the resulting entity
     */
    protected abstract E extractEntity(String line);

    /**
     * Creates a string representation of an entity
     * @param entity - the entity we want to transform into a String
     * @return a string representing the entity
     */
    protected abstract String createEntityAsString(E entity);

    /**
     * Loads data from the file
     * @throws RepoException if reading from file fails
     */
    private void loadData(){
//        InputStream inputStream = getClass().getResourceAsStream(fileName);
//
//        if (inputStream == null) {
//            throw new IllegalArgumentException("File not found on classpath: " + fileName);
//        }

        Path path = Path.of(fileName);
        if(!Files.exists(path)){
            return;
        }

        List<String> lines;
        try (Stream<String> s = Files.lines(path, StandardCharsets.UTF_8)) {   // the stream keeps the file open
            lines = s.collect(Collectors.toList());
        } catch (IOException | UncheckedIOException e) {
            throw new RepoException("Cannot read " + fileName, e);
        }
        IntStream.range(0, lines.size())
                .filter(i -> !lines.get(i).isBlank())
                .forEach(i -> loadLine(i + 1, lines.get(i)));

//        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
//            String line;
//            int lineNr = 0;
//            while ((line = reader.readLine()) != null) {
//                lineNr++;
//                if (line.isBlank())
//                    continue;
//
//                try{
//                    E entity = extractEntity(line);
//                    if(super.save(entity) != null){
//                        throw new RepoException(fileName + ", line " + lineNr + ": duplicate id");
//                    }
//                } catch (NumberFormatException | DateTimeParseException | ValidationException e){
//                    throw new RepoException(fileName + ", line " + lineNr + ": " + e.getMessage(), e);
//                }
//
//            }
//        } catch (FileNotFoundException e) {
//            //System.out.println("File not found!");
//            return;
//        } catch (IOException e) {
//            throw new RepoException("Error reading file " + fileName + "\n", e);
//        }
    }

    /**
     * Loads a line
     * @param lineNo line number
     * @param line the line
     * @throws RepoException if the line is corrupt
     */
    private void loadLine(int lineNo, String line) {
        try {
            if (super.save(extractEntity(line)) != null) {
                throw new RepoException(fileName + ", line " + lineNo + ": duplicate id");
            }
        } catch (NumberFormatException | DateTimeParseException | ValidationException e) {
            throw new RepoException(fileName + ", line " + lineNo + ": " + e.getMessage(), e);
        }
    }

    /**
     * Writes data to the file
     * @throws RepoException if writing to file fails
     */
    private void writeToFile(){

        Path path = Path.of(fileName);
        try {
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }
            List<String> lines = super.toStream()
                    .map(this::createEntityAsString)
                    .collect(Collectors.toList());
            Files.write(path, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RepoException("Cannot write " + fileName, e);
        }

//        try(BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))){
//            for(E entity : super.findAll()){
//                String entityStr = createEntityAsString(entity);
//                writer.write(entityStr);
//                writer.newLine();
//            }
//        }
//        catch (IOException e){
//            throw new RepoException("File " + fileName + " could not be opened\n", e);
//        }

    }

    /**
     * Stores an entity
     * @param entity - the entity we want to add
     * @return null - if the entity was saved, or entity - if the entity already exists
     * @throws IllegalArgumentException if entity is null
     * @throws exception.ValidationException if entity is not valid
     * @throws RepoException if writing to file fails
     */
    @Override
    public E save(E entity){
        E result = super.save(entity);
        if(result == null){
            writeToFile();
        }
        return result;
    }

    /**
     * Deletes an entity by ID
     * @param id - the ID of the entity we want to delete
     * @return the entity with the given ID if successfully deleted, or null if the entity does not exist
     * @throws IllegalArgumentException if id is null
     */
    @Override
    public E delete(ID id){
        E result = super.delete(id);
        if(result != null){
            writeToFile();
        }
        return result;
    }

    /**
     * Updates an entity
     * @param entity - the new entity to update
     * @return null if the entity was modified, or entity if the entity ID does not exist
     * @throws IllegalArgumentException if entity is null
     * @throws exception.ValidationException if entity is not valid
     */
    @Override
    public E update(E entity){
        E result = super.update(entity);
        if(result == null){
            writeToFile();
        }
        return result;
    }

}
