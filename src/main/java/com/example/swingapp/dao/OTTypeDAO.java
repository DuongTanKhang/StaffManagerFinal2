package com.example.swingapp.dao;

import com.example.swingapp.model.OTType;
import com.example.swingapp.util.DBConnection;

import java.sql.*;
import java.util.*;

public class OTTypeDAO implements BaseDAO<OTType> {

    @Override
    public boolean insert(OTType o) {
        String sql = "INSERT INTO tbl_ot_type(ot_name, ot_start, ot_end) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, o.getOtName());
            ps.setTime(2, o.getOtStart());
            ps.setTime(3, o.getOtEnd());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    @Override
    public boolean update(OTType o) {
        String sql = "UPDATE tbl_ot_type SET ot_name=?, ot_start=?, ot_end=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, o.getOtName());
            ps.setTime(2, o.getOtStart());
            ps.setTime(3, o.getOtEnd());
            ps.setInt(4, o.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM tbl_ot_type WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    @Override
    public List<OTType> getAll() {
        List<OTType> list = new ArrayList<>();
        String sql = "SELECT * FROM tbl_ot_type";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new OTType(
                        rs.getInt("id"),
                        rs.getString("ot_name"),
                        rs.getTime("ot_start"),
                        rs.getTime("ot_end")
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
}
