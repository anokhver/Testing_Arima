package cz.cvut.fel.pjv.Controllers.GameLogicControllers;

import cz.cvut.fel.pjv.Models.*;
import cz.cvut.fel.pjv.utils.Constants;
import cz.cvut.fel.pjv.utils.IImageHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class MoveHandlerTest {

    private BoardModel board;
    private MoveHandler moveHandler;

    @Mock
    private IImageHandler imageHandler;

    @BeforeEach
    void setUp()
    {
        MockitoAnnotations.initMocks(this);
        when(imageHandler.getImage(any(PieceType.class))).thenReturn(null);
        board = new BoardModel(null);
        moveHandler = new MoveHandler(board, null);
    }

    @Test
    void tryMovePiece()
    {
        Piece p = new Piece(PieceType.ELEPHANT_G, 20, null, imageHandler);
        board.setPiece(p);
        BoardField startField = board.getField(20);
        BoardField endField = board.getField(28);
        BoardField forceMoveField = null;
        MoveInfo moveInfo = new MoveInfo(startField, endField, forceMoveField);
        moveHandler.tryMovePiece(moveInfo, 4, Color.Gold);
        assertAll(
                () -> assertFalse(board.getField(20).hasPiece()),
                () -> assertEquals(p, board.getField(28).getPiece())
        );
    }

    @Test
    void isLegalMoveNormal()
    {
        Piece p = new Piece(PieceType.ELEPHANT_G, 20, null, imageHandler);
        board.setPiece(p);
        BoardField startField = board.getField(20);
        BoardField endField = board.getField(28);
        BoardField forceMoveField = null;
        MoveInfo moveInfo = new MoveInfo(startField, endField, forceMoveField);
        assertTrue(moveHandler.isLegalMove(moveInfo, 4, Color.Gold));
    }

    @Test
    void isLegalMoveFrozen() {
        // Test if a move is illegal when a piece is frozen
        Piece p1 = new Piece(PieceType.ELEPHANT_G, 28, null, imageHandler);
        Piece p2 = new Piece(PieceType.DOG_S, 29, null, imageHandler);
        board.setPiece(p1);
        board.setPiece(p2);
        BoardField startField = board.getField(29);
        BoardField endField = board.getField(30);
        BoardField forceMoveField = null;
        MoveInfo moveInfo = new MoveInfo(startField, endField, forceMoveField);
        assertFalse(moveHandler.isLegalMove(moveInfo, 4, Color.Silver));
    }

    @Test
    void isLegalMoveRabbitBackwards() {
        // Test if a move is illegal when a rabbit moves backwards
        Piece p1 = new Piece(PieceType.RABBIT_G, 28, null, imageHandler);
        board.setPiece(p1);
        BoardField startField = board.getField(28);
        BoardField endField = board.getField(36);
        BoardField forceMoveField = null;
        MoveInfo moveInfo = new MoveInfo(startField, endField, forceMoveField);
        assertFalse(moveHandler.isLegalMove(moveInfo, 4, Color.Gold));
    }

    @Test
    void isLegalMoveOtherPlayer() {
        // Test if a move is illegal when trying to move another player's piece
        Piece p1 = new Piece(PieceType.HORSE_G, 28, null, imageHandler);
        board.setPiece(p1);
        BoardField startField = board.getField(28);
        BoardField endField = board.getField(36);
        BoardField forceMoveField = null;
        MoveInfo moveInfo = new MoveInfo(startField, endField, forceMoveField);
        assertFalse(moveHandler.isLegalMove(moveInfo, 4, Color.Silver));
    }

    @Test
    void isLegalMoveDestinationHasPiece() {
        // Test if a move is illegal when the destination field already has a piece
        Piece p1 = new Piece(PieceType.CAT_S, 28, null, imageHandler);
        Piece p2 = new Piece(PieceType.CAT_G, 27, null, imageHandler);
        board.setPiece(p1);
        board.setPiece(p2);
        BoardField startField = board.getField(28);
        BoardField endField = board.getField(27);
        BoardField forceMoveField = null;
        MoveInfo moveInfo = new MoveInfo(startField, endField, forceMoveField);
        assertFalse(moveHandler.isLegalMove(moveInfo, 4, Color.Silver));
    }

    @Test
    void isLegalMoveNotStrongEnough() {
        // Test if a move is illegal when the piece is not strong enough
        Piece p1 = new Piece(PieceType.CAT_S, 28, null, imageHandler);
        Piece p2 = new Piece(PieceType.CAT_G, 27, null, imageHandler);
        board.setPiece(p1);
        board.setPiece(p2);
        BoardField startField = board.getField(28);
        BoardField endField = board.getField(27);
        BoardField forceMoveField = board.getField(26);
        MoveInfo moveInfo = new MoveInfo(startField, endField, forceMoveField);
        assertFalse(moveHandler.isLegalMove(moveInfo, 4, Color.Silver));
    }

    @Test
    void isLegalMoveNotAdjacentEndField() {
        // Test if a move is illegal when the end field is not adjacent to the start field
        Piece p1 = new Piece(PieceType.CAT_S, 28, null, imageHandler);
        board.setPiece(p1);
        BoardField startField = board.getField(28);
        BoardField endField = board.getField(35);
        BoardField forceMoveField = null;
        MoveInfo moveInfo = new MoveInfo(startField, endField, forceMoveField);
        assertFalse(moveHandler.isLegalMove(moveInfo, 4, Color.Silver));
    }

    @Test
    void checkTraps()
    {
        // Test checking traps and removing pieces accordingly
        List<Piece> pieceSet = new ArrayList<>();
        pieceSet.add(new Piece(PieceType.HORSE_G, 18, null, imageHandler));
        pieceSet.add(new Piece(PieceType.RABBIT_S, 19, null, imageHandler));
        pieceSet.add(new Piece(PieceType.RABBIT_G, 20, null, imageHandler));
        pieceSet.add(new Piece(PieceType.RABBIT_S, 21, null, imageHandler));
        board.setPieceSet(pieceSet);
        moveHandler.checkTraps();
        assertAll(
                () -> assertFalse(board.getField(18).hasPiece()),
                () -> assertTrue(board.getField(19).hasPiece()),
                () -> assertTrue(board.getField(20).hasPiece()),
                () -> assertFalse(board.getField(21).hasPiece())
        );
    }

    //Pairwise testing for legal moves
    @ParameterizedTest
    @MethodSource("moveArgumentsProvider")
    void testIsLegalMove(boolean isOccupied, boolean isAdjacent, boolean isFrozen, Color pieceColor, boolean expectedIsLegalMove)
    {

        Piece piece = new Piece(PieceType.DOG_G, 20, null, imageHandler);
        board.setPiece(piece);
        BoardField startField = board.getField(20);
        BoardField endField;

        if (isAdjacent)
            endField = board.getField(21);
        else
            endField = board.getField(22);

        if (isOccupied)
        {
            Piece otherPiece = new Piece(PieceType.HORSE_S, endField.getIndex(), null, imageHandler);
            board.setPiece(otherPiece);
        }

        if (isFrozen)
        {
            Piece freezer = new Piece(PieceType.HORSE_S, startField.getIndex() + Constants.BOARD_SIZE, null, imageHandler);
            board.setPiece(freezer);
        }

        MoveInfo moveInfo = new MoveInfo(startField, endField, null);
        assertEquals(expectedIsLegalMove, moveHandler.isLegalMove(moveInfo, 4, pieceColor));

    }

    private static Stream<Arguments> moveArgumentsProvider() {
        return Stream.of(
                Arguments.of(false, false, false, Color.Silver, false),
                Arguments.of(false, false, false, Color.Gold, false),
                Arguments.of(false, false, true, Color.Silver, false),
                Arguments.of(false, false, true, Color.Gold, false),
                Arguments.of(false, true, false, Color.Silver, false),
                Arguments.of(false, true, false, Color.Gold, true),
                Arguments.of(false, true, true, Color.Silver, false),
                Arguments.of(false, true, true, Color.Gold, false),
                Arguments.of(true, false, false, Color.Silver, false),
                Arguments.of(true, false, false, Color.Gold, false),
                Arguments.of(true, false, true, Color.Silver, false),
                Arguments.of(true, false, true, Color.Gold, false),
                Arguments.of(true, true, false, Color.Silver, false),
                Arguments.of(true, true, false, Color.Gold, false),
                Arguments.of(true, true, true, Color.Silver, false),
                Arguments.of(true, true, true, Color.Gold, false)
                );
    }
}