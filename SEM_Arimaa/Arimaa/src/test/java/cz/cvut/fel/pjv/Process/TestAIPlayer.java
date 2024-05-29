package cz.cvut.fel.pjv.Process;

import cz.cvut.fel.pjv.Controllers.GameLogicControllers.IMoveHandler;
import cz.cvut.fel.pjv.Controllers.PlayerControllers.BasePlayer;
import cz.cvut.fel.pjv.Models.BoardField;
import cz.cvut.fel.pjv.Models.BoardModel;
import cz.cvut.fel.pjv.Models.Color;
import cz.cvut.fel.pjv.Models.MoveInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * AIPlayer with random moves. It gets all legal moves, including the ones, which require pulling and pushing.
 * Then it chooses one at random. AIPlayer uses a Timer to make a pause between moves. During the pause it disables
 * EndMove button.Also publishes at the end of each move
 */
public class TestAIPlayer extends BasePlayer
{
    private final BoardModel board;
    private final IMoveHandler moveHandler;
    public TestAIPlayer(Color color, BoardModel board, IMoveHandler moveHandler)
    {
        super(color);
        this.board = board;
        this.moveHandler = moveHandler;
    }
    public MoveInfo getOneAvailableMove() {
        List<MoveInfo> possibleMoves = new ArrayList<>();
        movesLeft = MAX_MOVES;

        for (var field : board.getData())
        {

            if (field.hasPiece()&&field.getPiece().getColor().equals(this.color))
            {
                List<BoardField> startAdjacentFields = board.getAdjacentFields(field);
                for (var startAdjField : startAdjacentFields) {
                    MoveInfo simpleMove = new MoveInfo(field, startAdjField, null);
                    if (moveHandler.isLegalMove(simpleMove, movesLeft, color))
                    {
                        possibleMoves.add(simpleMove);
                    }

                    for (var forceMoveField : startAdjacentFields)
                    {
                        MoveInfo pullMove = new MoveInfo(field, startAdjField, forceMoveField);
                        if (moveHandler.isLegalMove(pullMove, movesLeft, color)&& !possibleMoves.contains(pullMove))
                            possibleMoves.add(pullMove);
                    }
                    for (var forceMoveField : board.getAdjacentFields(startAdjField))
                    {
                        MoveInfo pushMove = new MoveInfo(field, startAdjField, forceMoveField);
                        if (moveHandler.isLegalMove(pushMove, movesLeft, color) && !possibleMoves.contains(pushMove))
                            possibleMoves.add(pushMove);
                    }
                }
            }
        }
        int size = possibleMoves.size();
        if (size==0)
        {
            return null;
        }
        Random random = new Random();
        MoveInfo chosenMove = possibleMoves.get(random.nextInt(size));

        movesLeft--;
        return chosenMove;
    }

}
