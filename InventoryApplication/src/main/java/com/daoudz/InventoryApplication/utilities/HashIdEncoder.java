package com.daoudz.InventoryApplication.utilities;

import org.hashids.Hashids;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class HashIdEncoder {


    private final Hashids hashids;

    public HashIdEncoder(@Value("${hashids.salt}") String salt) {
        this.hashids = new Hashids(salt, 10);
    }

    public String encode(Long id) {
        return hashids.encode(id);
    }

    public Long decode(String hash) {
        long[] decoded = hashids.decode(hash);
        return decoded.length > 0 ? decoded[0] : null;
    }

}
