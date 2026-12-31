package pro.weera.gold;
public class AutoTest{
 public static void main(String[] args){
 AutoGate a=new AutoGate(true),m=new AutoGate(false);
 for(int i=0;i<100;i++)if(a.trigger(8,960)||m.trigger(23000,960))throw new AssertionError();
 if(a.trigger(100,960)||a.trigger(0,960))throw new AssertionError();
 for(int i=1;i<=12;i++)if(a.trigger(100,960)!=(i==5))throw new AssertionError();
 System.out.println("PASS silence, manual, transient, 50ms detection, one-shot");
 }
}
