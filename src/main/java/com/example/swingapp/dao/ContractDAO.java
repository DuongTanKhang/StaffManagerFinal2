package com.example.swingapp.dao;

import com.example.swingapp.model.Contract;
import com.example.swingapp.util.DBConnection;

import java.sql.*;
import java.util.*;

public class ContractDAO implements BaseDAO<Contract> {

    @Override
    public boolean insert(Contract c) {
        String sql = "INSERT INTO tbl_contract(employee_id, start_date, end_date, salary, position, status) VALUES(?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, c.getEmployeeId());
            ps.setDate(2, c.getStartDate());
            ps.setDate(3, c.getEndDate());
            ps.setDouble(4, c.getSalary());
            ps.setString(5, c.getPosition());
            ps.setString(6, c.getStatus());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    @Override
    public boolean update(Contract c) {
        String sql = "UPDATE tbl_contract SET start_date=?, end_date=?, salary=?, position=?, status=? WHERE contract_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, c.getStartDate());
            ps.setDate(2, c.getEndDate());
            ps.setDouble(3, c.getSalary());
            ps.setString(4, c.getPosition());
            ps.setString(5, c.getStatus());
            ps.setInt(6, c.getContractId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM tbl_contract WHERE contract_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    @Override
    public List<Contract> getAll() {
        List<Contract> list = new ArrayList<>();
        String sql = "SELECT * FROM tbl_contract";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Contract(
                        rs.getInt("contract_id"),
                        rs.getInt("employee_id"),
                        rs.getDate("start_date"),
                        rs.getDate("end_date"),
                        rs.getDouble("salary"),
                        rs.getString("position"),
                        rs.getString("status")
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
}
