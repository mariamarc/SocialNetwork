package repo.filerepo;

import domain.Friendship;
import domain.Tuple;
import domain.validator.Validator;
import exception.ValidationException;

import java.time.LocalDateTime;

public class FriendshipFileRepository extends AbstractFileRepository<Tuple<Long, Long>, Friendship>{

    public FriendshipFileRepository(Validator<Friendship> validator, String fileName){
        super(validator, fileName);
    }

    @Override
    protected Friendship extractEntity(String line){
        String[] fields = line.split(";", -1);
        int size = fields.length;
        if(size != 3){
            throw new ValidationException("Line should contain only three fields!");
        }
        Friendship f = new Friendship(Long.parseLong(fields[0]), Long.parseLong(fields[1]), LocalDateTime.parse(fields[2]));
        //f.setId(id);
        return f;
    }

    @Override
    protected String createEntityAsString(Friendship entity){
        return entity.getFirstUserId() + ";" + entity.getSecondUserId() + ";" + entity.getFriendshipStartDate();
    }


}
