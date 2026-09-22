import java.util.ArrayList;
import java.util.List;

public class SingleLinkedList {

    private Node head;

    public boolean isEmpty() {
        return head == null;
    }

    public void tambahDepan(int data) {
        Node baru = new Node(data);
        baru.setNext(head);
        head = baru;
    }

    public void tambahBelakang(int data) {
        Node baru = new Node(data);
        if (head == null) {
            head = baru;
            return;
        }
        Node bantu = head;
        while (bantu.getNext() != null) {
            bantu = bantu.getNext();
        }
        bantu.setNext(baru);
    }

    public boolean hapusDepan() {
        if (head == null) {
            return false;
        }
        head = head.getNext();
        return true;
    }

    public boolean hapusNilai(int data) {
        if (head == null) {
            return false;
        }
        if (head.getData() == data) {
            head = head.getNext();
            return true;
        }
        Node bantu = head;
        while (bantu.getNext() != null && bantu.getNext().getData() != data) {
            bantu = bantu.getNext();
        }
        if (bantu.getNext() == null) {
            return false;
        }
        bantu.setNext(bantu.getNext().getNext());
        return true;
    }

    public int cari(int data) {
        Node bantu = head;
        int posisi = 1;
        while (bantu != null) {
            if (bantu.getData() == data) {
                return posisi;
            }
            bantu = bantu.getNext();
            posisi++;
        }
        return -1;
    }

    public List<Integer> keList() {
        List<Integer> hasil = new ArrayList<>();
        Node bantu = head;
        while (bantu != null) {
            hasil.add(bantu.getData());
            bantu = bantu.getNext();
        }
        return hasil;
    }

    @Override
    public String toString() {
        if (head == null) {
            return "List kosong!";
        }
        StringBuilder sb = new StringBuilder();
        Node bantu = head;
        while (bantu != null) {
            sb.append(bantu.getData()).append(" -> ");
            bantu = bantu.getNext();
        }
        sb.append("NULL");
        return sb.toString();
    }
}
