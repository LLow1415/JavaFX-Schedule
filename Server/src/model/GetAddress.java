package model;

import java.net.InetAddress;
import java.net.UnknownHostException;

public class GetAddress {
    public String getAddress(){
        try {
            InetAddress address1 = InetAddress.getLocalHost();
            String address = address1.toString().substring(address1.toString().indexOf('/') + 1);
            return address;
        } catch (UnknownHostException e) {
            throw new RuntimeException(e);
        }
    }
}
