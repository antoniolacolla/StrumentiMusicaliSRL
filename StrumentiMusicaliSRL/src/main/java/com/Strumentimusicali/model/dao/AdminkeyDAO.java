package com.Strumentimusicali.model.dao;

import com.Strumentimusicali.model.mo.Adminkey;

public interface AdminkeyDAO {
    Adminkey create(String key);
    void update(Adminkey adminkey);
    String Checkkey();
}