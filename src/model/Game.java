package model;

import java.util.Collection;
import java.util.List;

import static model.GameStatusEnum.COMPLETE;
import static model.GameStatusEnum.NON_STARTED;
import static model.GameStatusEnum.INCOMPLETE;

import static java.util.Objects.nonNull;
import static java.util.Objects.isNull;

public class Game {

    private final List<List<Space>> spaces;

    public Game(final List<List<Space>> spaces) {
        this.spaces = spaces;
    }

    public List<List<Space>> getSpaces() {
        return spaces;        
    }

    public GameStatusEnum getStatus() {
        if (spaces.stream().flatMap(Collection::stream).noneMatch(s -> !s.isFixed() && nonNull(s.getActual()))){
            return NON_STARTED;
        }

        return spaces.stream().flatMap(Collection::stream).anyMatch(s -> isNull(s.getActual())) ? INCOMPLETE : COMPLETE;
    }

    public boolean hasAnyErrors() {
        if(getStatus() == NON_STARTED) return false;
        return spaces.stream().flatMap(Collection::stream)
            .anyMatch(s -> nonNull(s) && !s.getActual().equals(s.getExpected()));
    }

    public boolean changeValue(final int col, final int row, final int value) {
        var space = this.spaces.get(col).get(row);
        if(space.isFixed()) return false;
        space.setActual(value);
        return true;
    }

    public boolean clearValue(final int col, final int row) {
        var space = this.spaces.get(col).get(row);
        if(space.isFixed()) return false;
        space.clearSpace();
        return true;
    }

    public void reset() {
        spaces.forEach(c -> c.forEach(Space::clearSpace));
    }

    public boolean gameIsFinished() {
        return !hasAnyErrors() && getStatus().equals(COMPLETE);
    }
}
