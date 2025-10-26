package com.example.swingapp.service;

import com.example.swingapp.dao.ContractDAO;
import com.example.swingapp.model.Contract;
import java.util.List;

public class ContractService {
    private final ContractDAO dao = new ContractDAO();

    public List<Contract> getAll() { return dao.getAll(); }
    public boolean add(Contract c) { return dao.insert(c); }
    public boolean update(Contract c) { return dao.update(c); }
    public boolean delete(int id) { return dao.delete(id); }
}
