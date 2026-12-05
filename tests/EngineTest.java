import com.tetrisringan.app.TetrisEngine;
public class EngineTest {
    static void check(boolean ok, String msg) { if(!ok) throw new AssertionError(msg); }
    public static void main(String[] args) {
        TetrisEngine g = new TetrisEngine();
        g.start(); check(g.active(),"start");
        for(int i=0;i<20;i++) g.move(-1);
        check(g.fits(g.type,g.rotation,g.x,g.y),"left wall");
        check(!g.move(-1),"wall blocked");
        g.swapHold(); int held=g.hold; int type=g.type;
        g.swapHold(); check(g.hold==held && g.type==type,"hold once per piece");
        g.paused=true; int oldY=g.y; g.drop(); g.down(true); check(g.y==oldY,"pause");
        g.paused=false;
        g.start();
        for(int row=16;row<20;row++) for(int col=0;col<10;col++) g.board[row][col]=col==4?0:2;
        g.type=0; g.rotation=1; g.x=2; g.y=0;
        g.drop(); check(g.lines==4,"four line clear"); check(g.score>=800,"tetris score");
        g.start(); g.type=3; g.rotation=0; g.x=3; g.y=0;
        g.board[0][4]=1; check(!g.fits(3,0,3,0),"collision");
        java.util.Random random = new java.util.Random(12);
        for(int run=0;run<100;run++) {
            g.start();
            for(int turn=0;turn<200&&!g.over;turn++) {
                for(int i=0;i<random.nextInt(4);i++) g.rotate();
                int dir=random.nextBoolean()?1:-1;
                for(int i=0;i<random.nextInt(10);i++) g.move(dir);
                if(random.nextInt(8)==0) g.swapHold();
                g.drop();
                for(int[] row:g.board) for(int value:row) check(value>=0&&value<=7,"cell range");
            }
        }
        System.out.println("PASS: start, movement, collision, hold, pause, four-line clear, scoring, 100 randomized games");
    }
}
