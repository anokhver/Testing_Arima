package cz.cvut.fel.pjv.Controllers.GameLogicControllers;

import cz.cvut.fel.pjv.Controllers.MessageControllers.*;
import cz.cvut.fel.pjv.Controllers.PlayerControllers.BasePlayer;
import cz.cvut.fel.pjv.Controllers.PlayerControllers.Player;
import cz.cvut.fel.pjv.Models.*;
import cz.cvut.fel.pjv.utils.IImageHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;


import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class MoveEnderTest {

    @Mock
    private IImageHandler imageHandler;

    @Mock
    private ISubscriber sub;

    private IMessageBroker broker;
    private IPublisher moveEnderPublisher;
    private BoardModel board;
    private MoveHandler moveHandler;
    private Player player1;
    private BasePlayer player2;
    private MoveEnder moveEnder;

    @BeforeEach
    void setUp()
    {
        MockitoAnnotations.initMocks(this);
        when(imageHandler.getImage(any(PieceType.class))).thenReturn(null);
        broker = new MessageBroker();
        broker.addSubscriber(MessageType.EndGame, sub);
        moveEnderPublisher = new ConcretePublisher(broker);
        board = new BoardModel(null);
        moveHandler = new MoveHandler(board, null);
        player1 = new Player(Color.Gold, moveHandler, null, null);
        player2 = new Player(Color.Silver, moveHandler, null, null);
        moveEnder = new MoveEnder(board, player1, player2, player1, moveHandler, moveEnderPublisher);
    }

    @Test
    void rabbitsDoNotExist()
    {
        Piece p1 = new Piece(PieceType.ELEPHANT_G, 20,null,imageHandler);
        Piece p2 = new Piece(PieceType.CAT_G, 21,null,imageHandler);
        Piece p3 = new Piece(PieceType.RABBIT_G, 41,null,imageHandler);
        Piece p4 = new Piece(PieceType.RABBIT_S, 36,null,imageHandler);
        board.setPiece(p1);
        board.setPiece(p2);
        board.setPiece(p3);
        board.setPiece(p4);
        MoveInfo mi = new MoveInfo(board.getField(41),board.getField(42),null);
        player1.move(mi);
        moveEnder.receiveMessage(MessageType.EndMove, 3);
        verify(sub).receiveMessage(MessageType.EndGame, "Winner is Silver player\n");
    }

    @Test
    void rabbitsExist()
    {
        Piece p1 = new Piece(PieceType.RABBIT_G, 20,null,imageHandler);
        Piece p2 = new Piece(PieceType.CAT_G, 21,null,imageHandler);
        Piece p3 = new Piece(PieceType.RABBIT_S, 36,null,imageHandler);
        board.setPiece(p1);
        board.setPiece(p2);
        board.setPiece(p3);
        MoveInfo mi = new MoveInfo(board.getField(21),board.getField(29),null);
        player1.move(mi);
        moveEnder.receiveMessage(MessageType.EndMove, 3);
        verify(sub, never()).receiveMessage(any(), any());
    }

    @Test
    void noPossibleMoves()
    {
        Piece p1 = new Piece(PieceType.RABBIT_S, 27,null,imageHandler);
        Piece p2 = new Piece(PieceType.RABBIT_G, 25,null,imageHandler);
        Piece p3 = new Piece(PieceType.RABBIT_G, 35,null,imageHandler);
        Piece p4 = new Piece(PieceType.RABBIT_G, 28,null,imageHandler);
        board.setPiece(p1);
        board.setPiece(p2);
        board.setPiece(p3);
        board.setPiece(p4);
        MoveInfo mi = new MoveInfo(board.getField(25),board.getField(26),null);
        player1.move(mi);
        moveEnder.receiveMessage(MessageType.EndMove, 0);
        verify(sub).receiveMessage(MessageType.EndGame, "Winner is Gold player\n");
    }

    @Test
    void rabbitOnTheLastRow()
    {
        Piece p1 = new Piece(PieceType.RABBIT_G, 9,null,imageHandler);
        Piece p2 = new Piece(PieceType.CAT_G, 21,null,imageHandler);
        Piece p3 = new Piece(PieceType.RABBIT_S, 36,null,imageHandler);
        board.setPiece(p1);
        board.setPiece(p2);
        board.setPiece(p3);
        MoveInfo mi = new MoveInfo(board.getField(9),board.getField(1),null);
        player1.move(mi);
        moveEnder.receiveMessage(MessageType.EndMove, 3);
        verify(sub).receiveMessage(MessageType.EndGame, "Winner is Gold player\n");
    }
}