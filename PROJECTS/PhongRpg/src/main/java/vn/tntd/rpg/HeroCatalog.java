package vn.tntd.rpg;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * PhongRpg 2.0.0 — 30 tướng Tây Du (10 gốc + 9 chỉ định + 10 gốc mới + Hạo Thiên Khuyển), 9 bậc × 9 tầng, 120 chiêu.
 * Dữ liệu đồng bộ 100% với content/heroes/tntd_heroes.yml và PhongSkills.SkillCatalog/SkillSpecs.
 */
public final class HeroCatalog {

    private HeroCatalog() {}

    public static final List<String> HEROES = List.of(
            "Tôn Ngộ Không", "Trư Bát Giới", "Thái Thượng Lão Quân", "Dương Ngọc Hoàn",
            "Phi Thiên", "Hàng Ma", "Như Lai", "Bạch Cốt Phu Nhân",
            "Lục Nhĩ Mĩ Hầu", "Đường Tam Tạng", "Dao Trì Kim Mẫu", "Đấu Chiến Thắng Phật",
            "Quan Thế Âm Bồ Tát", "Na Tra", "Ngưu Ma Vương", "Cửu Thiên Thần Nữ",
            "Sa Ngộ Tịnh", "Vạn Thánh Long Vương", "Vạn Thánh Công Chúa", "Nhị Lang Thần Dương Tiễn",
            "Bạch Long Mã Tiểu Bạch", "Thiết Phiến Công Chúa", "Hồng Hài Nhi", "Trấn Nguyên Tử Đại Tiên",
            "Thái Bạch Kim Tinh", "Ngọc Hoàng Đại Đế", "Thác Tháp Lý Thiên Vương", "Diêm La Vương",
            "Địa Tạng Vương Bồ Tát", "Hạo Thiên Khuyển"
    );

    public static final int HERO_COUNT = 30;
    public static final int SKILL_COUNT = 120;

    public static String normalizeHero(String raw) {
        if (raw == null) return "";
        String t = raw.trim();
        if (t.isEmpty()) return "";
        if (t.equalsIgnoreCase("Hằng Ma") || t.equalsIgnoreCase("Hang Ma")) return "Hàng Ma";
        if (t.equalsIgnoreCase("Lục Nhĩ") || t.equalsIgnoreCase("Luc Nhi")) return "Lục Nhĩ Mĩ Hầu";
        if (t.equalsIgnoreCase("Hạo Thiên") || t.equalsIgnoreCase("Hao Thien") || t.equalsIgnoreCase("Hạo Thiên Khuyển")
                || t.equalsIgnoreCase("Hao Thien Khuyen") || t.equalsIgnoreCase("Tiếu Thiên Khuyển")
                || t.equalsIgnoreCase("Tieu Thien Khuyen") || t.equalsIgnoreCase("Thiên Khuyển")) return "Hạo Thiên Khuyển";
        for (String h : HEROES) {
            if (h.equalsIgnoreCase(t)) return h;
        }
        return t;
    }

    public static final String[] RANK_NAMES = {
            "Phàm Nhân", "Luyện Khí", "Khai Nguyên", "Ly Hợp", "Chân Nguyên",
            "Thần Du", "Siêu Phàm", "Nhập Thánh", "Thánh Vương", "Hư Vương",
            "Đạo Nguyên", "Đế Tôn", "Khai Thiên", "Tạo Vật", "Sáng Thế"
    };

    public static String rankName(int rank) {
        int i = Math.max(0, Math.min(RANK_NAMES.length - 1, rank - 1));
        return RANK_NAMES[i];
    }

    private static final Map<String, String[]> SKILLS = new LinkedHashMap<>();
    private static final Map<String, String> SKILL_LABELS = new LinkedHashMap<>();

    static {
        SKILLS.put("Tôn Ngộ Không", new String[]{
                "TNTD_TonNgoKhong_KimCoBong", "TNTD_TonNgoKhong_CanDauVan", "TNTD_TonNgoKhong_HoaNhanKimTinh", "TNTD_TonNgoKhong_DaiNaoThienCung"});
        SKILL_LABELS.put("TNTD_TonNgoKhong_KimCoBong", "Kim Cô Bổng");
        SKILL_LABELS.put("TNTD_TonNgoKhong_CanDauVan", "Cân Đẩu Vân");
        SKILL_LABELS.put("TNTD_TonNgoKhong_HoaNhanKimTinh", "Hỏa Nhãn Kim Tinh");
        SKILL_LABELS.put("TNTD_TonNgoKhong_DaiNaoThienCung", "Đại Náo Thiên Cung");
        SKILLS.put("Trư Bát Giới", new String[]{
                "TNTD_TruBatGioi_DinhBaDapDat", "TNTD_TruBatGioi_KhieuKhich", "TNTD_TruBatGioi_AnNoHoiSuc", "TNTD_TruBatGioi_ThienBongNguyenSoai"});
        SKILL_LABELS.put("TNTD_TruBatGioi_DinhBaDapDat", "Đinh Ba Đập Đất");
        SKILL_LABELS.put("TNTD_TruBatGioi_KhieuKhich", "Khiêu Khích");
        SKILL_LABELS.put("TNTD_TruBatGioi_AnNoHoiSuc", "Ăn No Hồi Sức");
        SKILL_LABELS.put("TNTD_TruBatGioi_ThienBongNguyenSoai", "Thiên Bồng Nguyên Soái");
        SKILLS.put("Thái Thượng Lão Quân", new String[]{
                "TNTD_LaoQuan_TamMuoiChanHoa", "TNTD_LaoQuan_BatQuaiLo", "TNTD_LaoQuan_KimDanHoThe", "TNTD_LaoQuan_ThienHoaLuyenDan"});
        SKILL_LABELS.put("TNTD_LaoQuan_TamMuoiChanHoa", "Tam Muội Chân Hỏa");
        SKILL_LABELS.put("TNTD_LaoQuan_BatQuaiLo", "Bát Quái Lô");
        SKILL_LABELS.put("TNTD_LaoQuan_KimDanHoThe", "Kim Đan Hộ Thể");
        SKILL_LABELS.put("TNTD_LaoQuan_ThienHoaLuyenDan", "Thiên Hỏa Luyện Đan");
        SKILLS.put("Dương Ngọc Hoàn", new String[]{
                "TNTD_NgocHoan_PhuDungTanVu", "TNTD_NgocHoan_HongNhanKhuc", "TNTD_NgocHoan_HoaVuKinhHong", "TNTD_NgocHoan_ThienNuGiangThe"});
        SKILL_LABELS.put("TNTD_NgocHoan_PhuDungTanVu", "Phù Dung Tán Vũ");
        SKILL_LABELS.put("TNTD_NgocHoan_HongNhanKhuc", "Hồng Nhan Khúc");
        SKILL_LABELS.put("TNTD_NgocHoan_HoaVuKinhHong", "Hoa Vũ Kinh Hồng");
        SKILL_LABELS.put("TNTD_NgocHoan_ThienNuGiangThe", "Thiên Nữ Giáng Thế");
        SKILLS.put("Phi Thiên", new String[]{
                "TNTD_PhiThien_PhiThienLienKich", "TNTD_PhiThien_VuDieuPhiThien", "TNTD_PhiThien_LuaTroiXuyenVan", "TNTD_PhiThien_ThienYVoPhung"});
        SKILL_LABELS.put("TNTD_PhiThien_PhiThienLienKich", "Phi Thiên Liên Kích");
        SKILL_LABELS.put("TNTD_PhiThien_VuDieuPhiThien", "Vũ Điệu Phi Thiên");
        SKILL_LABELS.put("TNTD_PhiThien_LuaTroiXuyenVan", "Lửa Trời Xuyên Vân");
        SKILL_LABELS.put("TNTD_PhiThien_ThienYVoPhung", "Thiên Y Vô Phùng");
        SKILLS.put("Hàng Ma", new String[]{
                "TNTD_HangMa_HangMaHoaChuong", "TNTD_HangMa_LuaDiaNguc", "TNTD_HangMa_ThieuDotHuyetMach", "TNTD_HangMa_DaiHoaThieuThien"});
        SKILL_LABELS.put("TNTD_HangMa_HangMaHoaChuong", "Hàng Ma Hỏa Chưởng");
        SKILL_LABELS.put("TNTD_HangMa_LuaDiaNguc", "Lửa Địa Ngục");
        SKILL_LABELS.put("TNTD_HangMa_ThieuDotHuyetMach", "Thiêu Đốt Huyết Mạch");
        SKILL_LABELS.put("TNTD_HangMa_DaiHoaThieuThien", "Đại Hỏa Thiêu Thiên");
        SKILLS.put("Như Lai", new String[]{
                "TNTD_NhuLai_PhatQuangPhoChieu", "TNTD_NhuLai_KimThanBatHoai", "TNTD_NhuLai_NguChiSon", "TNTD_NhuLai_ThienPhatGiangThe"});
        SKILL_LABELS.put("TNTD_NhuLai_PhatQuangPhoChieu", "Phật Quang Phổ Chiếu");
        SKILL_LABELS.put("TNTD_NhuLai_KimThanBatHoai", "Kim Thân Bất Hoại");
        SKILL_LABELS.put("TNTD_NhuLai_NguChiSon", "Ngũ Chỉ Sơn");
        SKILL_LABELS.put("TNTD_NhuLai_ThienPhatGiangThe", "Thiên Phật Giáng Thế");
        SKILLS.put("Bạch Cốt Phu Nhân", new String[]{
                "TNTD_BachCot_XuongTrangTrao", "TNTD_BachCot_HutHon", "TNTD_BachCot_ThiKhiLanTran", "TNTD_BachCot_VanCotHoaSinh"});
        SKILL_LABELS.put("TNTD_BachCot_XuongTrangTrao", "Xương Trắng Trào");
        SKILL_LABELS.put("TNTD_BachCot_HutHon", "Hút Hồn");
        SKILL_LABELS.put("TNTD_BachCot_ThiKhiLanTran", "Thi Khí Lan Tràn");
        SKILL_LABELS.put("TNTD_BachCot_VanCotHoaSinh", "Vạn Cốt Hóa Sinh");
        SKILLS.put("Lục Nhĩ Mĩ Hầu", new String[]{
                "TNTD_LucNhi_LinhNhiThinhPhong", "TNTD_LucNhi_PhanThanAoAnh", "TNTD_LucNhi_HauQuyenLienHoan", "TNTD_LucNhi_LucNhiChanThien"});
        SKILL_LABELS.put("TNTD_LucNhi_LinhNhiThinhPhong", "Linh Nhĩ Thính Phong");
        SKILL_LABELS.put("TNTD_LucNhi_PhanThanAoAnh", "Phân Thân Ảo Ảnh");
        SKILL_LABELS.put("TNTD_LucNhi_HauQuyenLienHoan", "Hầu Quyền Liên Hoàn");
        SKILL_LABELS.put("TNTD_LucNhi_LucNhiChanThien", "Lục Nhĩ Chấn Thiên");
        SKILLS.put("Đường Tam Tạng", new String[]{
                "TNTD_TamTang_KimCoChu", "TNTD_TamTang_NiemKinhHoiSinh", "TNTD_TamTang_CaSaBaoHo", "TNTD_TamTang_PhatQuangDoThe"});
        SKILL_LABELS.put("TNTD_TamTang_KimCoChu", "Kim Cô Chú");
        SKILL_LABELS.put("TNTD_TamTang_NiemKinhHoiSinh", "Niệm Kinh Hồi Sinh");
        SKILL_LABELS.put("TNTD_TamTang_CaSaBaoHo", "Cà Sa Bảo Hộ");
        SKILL_LABELS.put("TNTD_TamTang_PhatQuangDoThe", "Phật Quang Độ Thế");
        SKILLS.put("Dao Trì Kim Mẫu", new String[]{
                "TNTD_KimMau_SuongSenHoiSinh", "TNTD_KimMau_DaoTienBatLao", "TNTD_KimMau_HoanMenhCanKhon", "TNTD_KimMau_VanHoaThanhMau"});
        SKILL_LABELS.put("TNTD_KimMau_SuongSenHoiSinh", "Sương Sen Hồi Sinh");
        SKILL_LABELS.put("TNTD_KimMau_DaoTienBatLao", "Đào Tiên Bất Lão");
        SKILL_LABELS.put("TNTD_KimMau_HoanMenhCanKhon", "Hoán Mệnh Càn Khôn");
        SKILL_LABELS.put("TNTD_KimMau_VanHoaThanhMau", "Vạn Hoa Thánh Mẫu");
        SKILLS.put("Đấu Chiến Thắng Phật", new String[]{
                "TNTD_DauChien_PhaVanQuyen", "TNTD_DauChien_BoChienVan", "TNTD_DauChien_ThangPhatAn", "TNTD_DauChien_DaiChienPhatThien"});
        SKILL_LABELS.put("TNTD_DauChien_PhaVanQuyen", "Phá Vân Quyền");
        SKILL_LABELS.put("TNTD_DauChien_BoChienVan", "Bộ Chiến Vân");
        SKILL_LABELS.put("TNTD_DauChien_ThangPhatAn", "Thắng Phật Ấn");
        SKILL_LABELS.put("TNTD_DauChien_DaiChienPhatThien", "Đại Chiến Thắng Phật Thiên");
        SKILLS.put("Quan Thế Âm Bồ Tát", new String[]{
                "TNTD_QuanAm_CamLoPhoTu", "TNTD_QuanAm_TinhBinhHoThe", "TNTD_QuanAm_LienHoaTranHon", "TNTD_QuanAm_ThienThuDoThe"});
        SKILL_LABELS.put("TNTD_QuanAm_CamLoPhoTu", "Cam Lồ Phổ Tứ");
        SKILL_LABELS.put("TNTD_QuanAm_TinhBinhHoThe", "Tịnh Bình Hộ Thế");
        SKILL_LABELS.put("TNTD_QuanAm_LienHoaTranHon", "Liên Hoa Trấn Hồn");
        SKILL_LABELS.put("TNTD_QuanAm_ThienThuDoThe", "Thiên Thủ Thiên Nhãn Độ Thế");
        SKILLS.put("Na Tra", new String[]{
                "TNTD_NaTra_PhongHoaThuong", "TNTD_NaTra_PhongHoaLuan", "TNTD_NaTra_CanKhonVong", "TNTD_NaTra_TamDauLucTy"});
        SKILL_LABELS.put("TNTD_NaTra_PhongHoaThuong", "Phong Hỏa Thương");
        SKILL_LABELS.put("TNTD_NaTra_PhongHoaLuan", "Phong Hỏa Luân");
        SKILL_LABELS.put("TNTD_NaTra_CanKhonVong", "Càn Khôn Vòng");
        SKILL_LABELS.put("TNTD_NaTra_TamDauLucTy", "Tam Đầu Lục Tỷ Hóa Thân");
        SKILLS.put("Ngưu Ma Vương", new String[]{
                "TNTD_NguuMa_CuPhuTranDia", "TNTD_NguuMa_MaNguuGam", "TNTD_NguuMa_BatDongMaThan", "TNTD_NguuMa_VanThuTrieuTay"});
        SKILL_LABELS.put("TNTD_NguuMa_CuPhuTranDia", "Cự Phủ Trấn Địa");
        SKILL_LABELS.put("TNTD_NguuMa_MaNguuGam", "Ma Ngưu Gầm");
        SKILL_LABELS.put("TNTD_NguuMa_BatDongMaThan", "Bất Động Ma Thân");
        SKILL_LABELS.put("TNTD_NguuMa_VanThuTrieuTay", "Vạn Thú Triều Tây");
        SKILLS.put("Cửu Thiên Thần Nữ", new String[]{
                "TNTD_CuuThien_TienAmKhuc", "TNTD_CuuThien_HuyenVuTran", "TNTD_CuuThien_ThanQuangHoThe", "TNTD_CuuThien_CuuThienNgocVuc"});
        SKILL_LABELS.put("TNTD_CuuThien_TienAmKhuc", "Tiên Âm Khúc");
        SKILL_LABELS.put("TNTD_CuuThien_HuyenVuTran", "Huyền Vũ Trận");
        SKILL_LABELS.put("TNTD_CuuThien_ThanQuangHoThe", "Thần Quang Hộ Thể");
        SKILL_LABELS.put("TNTD_CuuThien_CuuThienNgocVuc", "Cửu Thiên Ngọc Vực");
        SKILLS.put("Sa Ngộ Tịnh", new String[]{
                "TNTD_SaNgo_KhangYeuTruong", "TNTD_SaNgo_SaMacCanBuoc", "TNTD_SaNgo_ThuyGioiTinhTho", "TNTD_SaNgo_KimThanLaHan"});
        SKILL_LABELS.put("TNTD_SaNgo_KhangYeuTruong", "Hàng Yêu Trượng");
        SKILL_LABELS.put("TNTD_SaNgo_SaMacCanBuoc", "Sa Mạc Cản Bước");
        SKILL_LABELS.put("TNTD_SaNgo_ThuyGioiTinhTho", "Thủy Giới Tịnh Thổ");
        SKILL_LABELS.put("TNTD_SaNgo_KimThanLaHan", "Kim Thân La Hán");
        SKILLS.put("Vạn Thánh Long Vương", new String[]{
                "TNTD_LongVuong_LongTucThuyTrieu", "TNTD_LongVuong_BangGiapLongLan", "TNTD_LongVuong_LoiDienLongChau", "TNTD_LongVuong_VanThanhLongHai"});
        SKILL_LABELS.put("TNTD_LongVuong_LongTucThuyTrieu", "Long Tức Thủy Triều");
        SKILL_LABELS.put("TNTD_LongVuong_BangGiapLongLan", "Băng Giáp Long Lân");
        SKILL_LABELS.put("TNTD_LongVuong_LoiDienLongChau", "Lôi Điện Long Châu");
        SKILL_LABELS.put("TNTD_LongVuong_VanThanhLongHai", "Vạn Thánh Long Hải");
        SKILLS.put("Vạn Thánh Công Chúa", new String[]{
                "TNTD_CongChua_ThanhAnChiHuy", "TNTD_CongChua_ChienThuatDieuBinh", "TNTD_CongChua_ThanQuyenCuuVien", "TNTD_CongChua_VanThanhQuangMinhGioi"});
        SKILL_LABELS.put("TNTD_CongChua_ThanhAnChiHuy", "Thánh Ấn Chỉ Huy");
        SKILL_LABELS.put("TNTD_CongChua_ChienThuatDieuBinh", "Chiến Thuật Điều Binh");
        SKILL_LABELS.put("TNTD_CongChua_ThanQuyenCuuVien", "Thần Quyền Cứu Viện");
        SKILL_LABELS.put("TNTD_CongChua_VanThanhQuangMinhGioi", "Vạn Thánh Quang Minh Giới");
        SKILLS.put("Nhị Lang Thần Dương Tiễn", new String[]{
                "TNTD_NhiLang_ThienNhanTram", "TNTD_NhiLang_KhieuThienKhuyen", "TNTD_NhiLang_PhucMaTamDao", "TNTD_NhiLang_PhapTuongNhiLang"});
        SKILL_LABELS.put("TNTD_NhiLang_ThienNhanTram", "Thiên Nhãn Trảm");
        SKILL_LABELS.put("TNTD_NhiLang_KhieuThienKhuyen", "Khiếu Thiên Khuyển");
        SKILL_LABELS.put("TNTD_NhiLang_PhucMaTamDao", "Phục Ma Tam Đao");
        SKILL_LABELS.put("TNTD_NhiLang_PhapTuongNhiLang", "Pháp Tướng Nhị Lang");
        SKILLS.put("Bạch Long Mã Tiểu Bạch", new String[]{
                "TNTD_BachLong_LongVanDap", "TNTD_BachLong_HoTongThanQuang", "TNTD_BachLong_ThanhLongCamLo", "TNTD_BachLong_BachLongHangThe"});
        SKILL_LABELS.put("TNTD_BachLong_LongVanDap", "Long Vân Đạp");
        SKILL_LABELS.put("TNTD_BachLong_HoTongThanQuang", "Hộ Tống Thần Quang");
        SKILL_LABELS.put("TNTD_BachLong_ThanhLongCamLo", "Thanh Long Cam Lồ");
        SKILL_LABELS.put("TNTD_BachLong_BachLongHangThe", "Bạch Long Hàng Thế");
        SKILLS.put("Thiết Phiến Công Chúa", new String[]{
                "TNTD_ThietPhien_PhienHoa", "TNTD_ThietPhien_CuongPhongPhien", "TNTD_ThietPhien_HoaDiemSonAn", "TNTD_ThietPhien_BaTieuHoaLongPhong"});
        SKILL_LABELS.put("TNTD_ThietPhien_PhienHoa", "Phiến Hỏa");
        SKILL_LABELS.put("TNTD_ThietPhien_CuongPhongPhien", "Cuồng Phong Phiến");
        SKILL_LABELS.put("TNTD_ThietPhien_HoaDiemSonAn", "Hỏa Diệm Sơn Ấn");
        SKILL_LABELS.put("TNTD_ThietPhien_BaTieuHoaLongPhong", "Ba Tiêu Hỏa Long Phong");
        SKILLS.put("Hồng Hài Nhi", new String[]{
                "TNTD_HongHai_TamMuoiHoaCau", "TNTD_HongHai_HoaXaLuot", "TNTD_HongHai_TamMuoiChanHoaAn", "TNTD_HongHai_TamMuoiLuyenNguc"});
        SKILL_LABELS.put("TNTD_HongHai_TamMuoiHoaCau", "Tam Muội Hỏa Cầu");
        SKILL_LABELS.put("TNTD_HongHai_HoaXaLuot", "Hỏa Xa Lướt");
        SKILL_LABELS.put("TNTD_HongHai_TamMuoiChanHoaAn", "Tam Muội Chân Hỏa Ấn");
        SKILL_LABELS.put("TNTD_HongHai_TamMuoiLuyenNguc", "Tam Muội Luyện Ngục");
        SKILLS.put("Trấn Nguyên Tử Đại Tiên", new String[]{
                "TNTD_TranNguyen_DiaTienTranTho", "TNTD_TranNguyen_CanKhonTuLy", "TNTD_TranNguyen_NhanSamQuaHoMenh", "TNTD_TranNguyen_DiaTienTranSon"});
        SKILL_LABELS.put("TNTD_TranNguyen_DiaTienTranTho", "Địa Tiên Trấn Thổ");
        SKILL_LABELS.put("TNTD_TranNguyen_CanKhonTuLy", "Càn Khôn Tụ Lý");
        SKILL_LABELS.put("TNTD_TranNguyen_NhanSamQuaHoMenh", "Nhân Sâm Quả Hộ Mệnh");
        SKILL_LABELS.put("TNTD_TranNguyen_DiaTienTranSon", "Địa Tiên Trấn Sơn");
        SKILLS.put("Thái Bạch Kim Tinh", new String[]{
                "TNTD_ThaiBach_TienSuChieu", "TNTD_ThaiBach_LoDanTienQuang", "TNTD_ThaiBach_NgocChiDieuHoa", "TNTD_ThaiBach_ThienDinhChieuLenh"});
        SKILL_LABELS.put("TNTD_ThaiBach_TienSuChieu", "Tiên Sứ Chiếu");
        SKILL_LABELS.put("TNTD_ThaiBach_LoDanTienQuang", "Lộ Dẫn Tiên Quang");
        SKILL_LABELS.put("TNTD_ThaiBach_NgocChiDieuHoa", "Ngọc Chỉ Điều Hòa");
        SKILL_LABELS.put("TNTD_ThaiBach_ThienDinhChieuLenh", "Thiên Đình Chiếu Lệnh");
        SKILLS.put("Ngọc Hoàng Đại Đế", new String[]{
                "TNTD_NgocHoang_ThienUyChuong", "TNTD_NgocHoang_ThienDinhPhapLenh", "TNTD_NgocHoang_VanTienTrieuBai", "TNTD_NgocHoang_ThienDeGiangLam"});
        SKILL_LABELS.put("TNTD_NgocHoang_ThienUyChuong", "Thiên Uy Chưởng");
        SKILL_LABELS.put("TNTD_NgocHoang_ThienDinhPhapLenh", "Thiên Đình Pháp Lệnh");
        SKILL_LABELS.put("TNTD_NgocHoang_VanTienTrieuBai", "Vạn Tiên Triều Bái");
        SKILL_LABELS.put("TNTD_NgocHoang_ThienDeGiangLam", "Thiên Đế Giáng Lâm");
        SKILLS.put("Thác Tháp Lý Thiên Vương", new String[]{
                "TNTD_LyThienVuong_ThapTran", "TNTD_LyThienVuong_KimLungHoSThan", "TNTD_LyThienVuong_ThatBaoTranYeu", "TNTD_LyThienVuong_ThienVuongHangMa"});
        SKILL_LABELS.put("TNTD_LyThienVuong_ThapTran", "Tháp Trấn");
        SKILL_LABELS.put("TNTD_LyThienVuong_KimLungHoSThan", "Kim Lung Hộ Thân");
        SKILL_LABELS.put("TNTD_LyThienVuong_ThatBaoTranYeu", "Thất Bảo Trấn Yêu");
        SKILL_LABELS.put("TNTD_LyThienVuong_ThienVuongHangMa", "Thiên Vương Hàng Ma");
        SKILLS.put("Diêm La Vương", new String[]{
                "TNTD_DiemLa_DiemHoaChuong", "TNTD_DiemLa_SoSinhTu", "TNTD_DiemLa_HonXich", "TNTD_DiemLa_UminhThamPhan"});
        SKILL_LABELS.put("TNTD_DiemLa_DiemHoaChuong", "Diêm Hỏa Chưởng");
        SKILL_LABELS.put("TNTD_DiemLa_SoSinhTu", "Sổ Sinh Tử");
        SKILL_LABELS.put("TNTD_DiemLa_HonXich", "Hồn Xích");
        SKILL_LABELS.put("TNTD_DiemLa_UminhThamPhan", "U Minh Thẩm Phán");
        SKILLS.put("Địa Tạng Vương Bồ Tát", new String[]{
                "TNTD_DiaTang_MinhChauChieuDuong", "TNTD_DiaTang_DiaNgucBatKhong", "TNTD_DiaTang_DoHonLien", "TNTD_DiaTang_DiaTangDoThe"});
        SKILL_LABELS.put("TNTD_DiaTang_MinhChauChieuDuong", "Minh Châu Chiếu Đường");
        SKILL_LABELS.put("TNTD_DiaTang_DiaNgucBatKhong", "Địa Ngục Bất Không");
        SKILL_LABELS.put("TNTD_DiaTang_DoHonLien", "Độ Hồn Liên");
        SKILL_LABELS.put("TNTD_DiaTang_DiaTangDoThe", "Địa Tạng Độ Thế");
        SKILLS.put("Hạo Thiên Khuyển", new String[]{
                "TNTD_HaoThien_CanhGiacThienNha", "TNTD_HaoThien_KhaiThienTruyAn", "TNTD_HaoThien_ThienKhuyenPhongBao", "TNTD_HaoThien_HaoThienThienKhuyen"});
        SKILL_LABELS.put("TNTD_HaoThien_CanhGiacThienNha", "Cảnh Giác Thiên Nha");
        SKILL_LABELS.put("TNTD_HaoThien_KhaiThienTruyAn", "Khai Thiên Truy Ấn");
        SKILL_LABELS.put("TNTD_HaoThien_ThienKhuyenPhongBao", "Thiên Khuyển Phong Bạo");
        SKILL_LABELS.put("TNTD_HaoThien_HaoThienThienKhuyen", "Hạo Thiên Thần Khuyển");
    }

    public static String[] skillsOf(String hero) {
        return SKILLS.get(normalizeHero(hero));
    }

    public static String skillLabel(String skillId) {
        if (skillId == null) return "";
        String mapped = SKILL_LABELS.get(skillId);
        if (mapped != null) return mapped;
        String tail = skillId;
        int i = tail.indexOf('_', 4);
        int j = i < 0 ? -1 : tail.indexOf('_', i + 1);
        if (j > 0) tail = tail.substring(j + 1);
        return tail.replaceAll("([a-z])([A-Z])", "$1 $2");
    }

    public static boolean isHero(String name) {
        return HEROES.contains(normalizeHero(name));
    }

    public static final class Stats {
        public final int atk, def, cc, mob, diff;
        public Stats(int atk, int def, int cc, int mob, int diff) {
            this.atk = atk; this.def = def; this.cc = cc; this.mob = mob; this.diff = diff;
        }
    }

    private static final Map<String, Stats> STATS = new LinkedHashMap<>();
    private static final Map<String, String> ROLE = new LinkedHashMap<>();
    private static final Map<String, String> ROLE_CODE = new LinkedHashMap<>();
    private static final Map<String, String> RACE = new LinkedHashMap<>();
    private static final Map<String, String> TITLE = new LinkedHashMap<>();
    private static final Map<String, String> RARITY = new LinkedHashMap<>();
    private static final Map<String, Integer> PRICE = new LinkedHashMap<>();
    private static final Map<String, String> LORE = new LinkedHashMap<>();
    private static final Map<String, String> WEAPON_NAME = new LinkedHashMap<>();
    private static final Map<String, String> WEAPON_MODEL = new LinkedHashMap<>();
    private static final Map<String, String> WEAPON_MATERIAL = new LinkedHashMap<>();
    private static final Map<String, Integer> COLOR = new LinkedHashMap<>();

    static {
        STATS.put("Tôn Ngộ Không", new Stats(5, 3, 3, 5, 3));
        ROLE.put("Tôn Ngộ Không", "Sát thương cận chiến");
        ROLE_CODE.put("Tôn Ngộ Không", "DPS");
        RACE.put("Tôn Ngộ Không", "Yêu tộc");
        TITLE.put("Tôn Ngộ Không", "Sát thương cận chiến");
        RARITY.put("Tôn Ngộ Không", "HIEM");
        PRICE.put("Tôn Ngộ Không", 1500);
        LORE.put("Tôn Ngộ Không", "Linh thạch sinh từ trời đất, đại náo Thiên Cung rồi quy y Tây Thiên. Gậy Như Ý quét sạch yêu ma, Hỏa Nhãn Kim Tinh soi thấu hóa hình.");
        WEAPON_NAME.put("Tôn Ngộ Không", "Gậy Như Ý");
        WEAPON_MODEL.put("Tôn Ngộ Không", "wpn_ruyi_jingu_bang");
        WEAPON_MATERIAL.put("Tôn Ngộ Không", "GOLDEN_HOE");
        COLOR.put("Tôn Ngộ Không", 0xFFD76A);
        STATS.put("Trư Bát Giới", new Stats(3, 5, 3, 4, 2));
        ROLE.put("Trư Bát Giới", "Hộ vệ tuyến đầu");
        ROLE_CODE.put("Trư Bát Giới", "TANK");
        RACE.put("Trư Bát Giới", "Yêu tộc");
        TITLE.put("Trư Bát Giới", "Hộ vệ tuyến đầu");
        RARITY.put("Trư Bát Giới", "THUONG");
        PRICE.put("Trư Bát Giới", 1200);
        LORE.put("Trư Bát Giới", "Thiên Bồng Nguyên Soái lỡ phạm thiên điều, đầu thai thành heo rồi theo Đường Tăng. Đinh Ba chắc khỏe, thân hình chịu đòn cho cả đội.");
        WEAPON_NAME.put("Trư Bát Giới", "Đinh Ba");
        WEAPON_MODEL.put("Trư Bát Giới", "wpn_dinh_ba");
        WEAPON_MATERIAL.put("Trư Bát Giới", "IRON_HOE");
        COLOR.put("Trư Bát Giới", 0x7ED957);
        STATS.put("Thái Thượng Lão Quân", new Stats(4, 3, 5, 3, 4));
        ROLE.put("Thái Thượng Lão Quân", "Pháp sư thiêu đốt");
        ROLE_CODE.put("Thái Thượng Lão Quân", "MAGE");
        RACE.put("Thái Thượng Lão Quân", "Tiên tộc");
        TITLE.put("Thái Thượng Lão Quân", "Pháp sư thiêu đốt");
        RARITY.put("Thái Thượng Lão Quân", "HIEM");
        PRICE.put("Thái Thượng Lão Quân", 2500);
        LORE.put("Thái Thượng Lão Quân", "Thái tổ Đan Đạo Thiên Đình, luyện Tam Muội Chân Hỏa trong Bát Quái Lô. Một đốt thiêu tan yêu khí lẫn hồn phách tà ma.");
        WEAPON_NAME.put("Thái Thượng Lão Quân", "Phất Trần");
        WEAPON_MODEL.put("Thái Thượng Lão Quân", "wpn_bat_qua_lo");
        WEAPON_MATERIAL.put("Thái Thượng Lão Quân", "STICK");
        COLOR.put("Thái Thượng Lão Quân", 0x9B7BE8);
        STATS.put("Dương Ngọc Hoàn", new Stats(2, 3, 4, 3, 3));
        ROLE.put("Dương Ngọc Hoàn", "Hỗ trợ hồi phục");
        ROLE_CODE.put("Dương Ngọc Hoàn", "SUPPORT");
        RACE.put("Dương Ngọc Hoàn", "Tiên tộc");
        TITLE.put("Dương Ngọc Hoàn", "Hỗ trợ hồi phục");
        RARITY.put("Dương Ngọc Hoàn", "THUONG");
        PRICE.put("Dương Ngọc Hoàn", 1800);
        LORE.put("Dương Ngọc Hoàn", "Tiên nữ cung Nghê Thường, lấy vũ điệu phù dung làm phép cứu người. Lụa Nghê Thường vung lên là sinh khí tràn khắp chiến trường.");
        WEAPON_NAME.put("Dương Ngọc Hoàn", "Lụa Nghê Thường");
        WEAPON_MODEL.put("Dương Ngọc Hoàn", "wpn_lua_nghe_thuong");
        WEAPON_MATERIAL.put("Dương Ngọc Hoàn", "STRING");
        COLOR.put("Dương Ngọc Hoàn", 0xFF8AB8);
        STATS.put("Phi Thiên", new Stats(5, 2, 2, 5, 4));
        ROLE.put("Phi Thiên", "Xạ thủ tầm xa");
        ROLE_CODE.put("Phi Thiên", "DPS");
        RACE.put("Phi Thiên", "Nhân tộc");
        TITLE.put("Phi Thiên", "Xạ thủ tầm xa");
        RARITY.put("Phi Thiên", "THUONG");
        PRICE.put("Phi Thiên", 1800);
        LORE.put("Phi Thiên", "Nữ xạ thủ Tây Vực với cây Tỳ Bà mang linh lực. Mỗi dây đàn là một mũi tên ánh sáng xuyên vân, trấn giữ tuyến sau.");
        WEAPON_NAME.put("Phi Thiên", "Tỳ Bà");
        WEAPON_MODEL.put("Phi Thiên", "wpn_ty_ba");
        WEAPON_MATERIAL.put("Phi Thiên", "CROSSBOW");
        COLOR.put("Phi Thiên", 0x5FD8FF);
        STATS.put("Hàng Ma", new Stats(4, 2, 4, 4, 3));
        ROLE.put("Hàng Ma", "Pháp sư hủy diệt");
        ROLE_CODE.put("Hàng Ma", "MAGE");
        RACE.put("Hàng Ma", "Nhân tộc");
        TITLE.put("Hàng Ma", "Pháp sư hủy diệt");
        RARITY.put("Hàng Ma", "THUONG");
        PRICE.put("Hàng Ma", 2000);
        LORE.put("Hàng Ma", "Hàng Ma Nhân giữ ải biên thùy, lấy lửa địa ngục rèn thành Hàng Ma Trượng. Chuyên săn quỷ dữ và thiêu rụi binh đoàn yêu ma.");
        WEAPON_NAME.put("Hàng Ma", "Hàng Ma Trượng");
        WEAPON_MODEL.put("Hàng Ma", "wpn_hang_ma_truong");
        WEAPON_MATERIAL.put("Hàng Ma", "IRON_SHOVEL");
        COLOR.put("Hàng Ma", 0xD9482F);
        STATS.put("Như Lai", new Stats(3, 5, 4, 3, 3));
        ROLE.put("Như Lai", "Hộ vệ khống chế");
        ROLE_CODE.put("Như Lai", "SUPPORT");
        RACE.put("Như Lai", "Phật tộc");
        TITLE.put("Như Lai", "Hộ vệ khống chế");
        RARITY.put("Như Lai", "HIEM");
        PRICE.put("Như Lai", 2500);
        LORE.put("Như Lai", "Đức Phật Như Lai, đấng tối cao Linh Sơn, một chưởng Ngũ Chỉ Sơn trấn giữ trời đất. Kim Thân bất hoại, từ bi mà nghiêm minh.");
        WEAPON_NAME.put("Như Lai", "Kim Liên");
        WEAPON_MODEL.put("Như Lai", "wpn_kim_lien");
        WEAPON_MATERIAL.put("Như Lai", "LILY_PAD");
        COLOR.put("Như Lai", 0xFFF2B0);
        STATS.put("Bạch Cốt Phu Nhân", new Stats(4, 2, 5, 3, 4));
        ROLE.put("Bạch Cốt Phu Nhân", "Triệu hồi hút máu");
        ROLE_CODE.put("Bạch Cốt Phu Nhân", "MAGE");
        RACE.put("Bạch Cốt Phu Nhân", "Quỷ tộc");
        TITLE.put("Bạch Cốt Phu Nhân", "Triệu hồi hút máu");
        RARITY.put("Bạch Cốt Phu Nhân", "HIEM");
        PRICE.put("Bạch Cốt Phu Nhân", 2500);
        LORE.put("Bạch Cốt Phu Nhân", "Yêu tinh Bạch Hổ Lĩnh, tu nghìn năm xương trắng thành hình. Cốt Trảo hút hồn phách, gọi bão xương nhấn chìm kẻ địch.");
        WEAPON_NAME.put("Bạch Cốt Phu Nhân", "Cốt Trảo");
        WEAPON_MODEL.put("Bạch Cốt Phu Nhân", "wpn_cot_trao");
        WEAPON_MATERIAL.put("Bạch Cốt Phu Nhân", "BONE");
        COLOR.put("Bạch Cốt Phu Nhân", 0xE0E0E0);
        STATS.put("Lục Nhĩ Mĩ Hầu", new Stats(4, 3, 3, 5, 3));
        ROLE.put("Lục Nhĩ Mĩ Hầu", "Đấu sĩ linh hoạt");
        ROLE_CODE.put("Lục Nhĩ Mĩ Hầu", "DPS");
        RACE.put("Lục Nhĩ Mĩ Hầu", "Yêu tộc");
        TITLE.put("Lục Nhĩ Mĩ Hầu", "Đấu sĩ linh hoạt");
        RARITY.put("Lục Nhĩ Mĩ Hầu", "THUONG");
        PRICE.put("Lục Nhĩ Mĩ Hầu", 1800);
        LORE.put("Lục Nhĩ Mĩ Hầu", "Lục Nhĩ Mĩ Hầu, kẻ mạo danh Tôn Ngộ Không với sáu tai nghe thấu trời đất. Thiết Bổng song hành cùng phân thân ảo ảnh.");
        WEAPON_NAME.put("Lục Nhĩ Mĩ Hầu", "Thiết Bổng");
        WEAPON_MODEL.put("Lục Nhĩ Mĩ Hầu", "wpn_thiet_bong");
        WEAPON_MATERIAL.put("Lục Nhĩ Mĩ Hầu", "IRON_AXE");
        COLOR.put("Lục Nhĩ Mĩ Hầu", 0xB0B0B0);
        STATS.put("Đường Tam Tạng", new Stats(1, 4, 4, 2, 2));
        ROLE.put("Đường Tam Tạng", "Hỗ trợ cứu đội");
        ROLE_CODE.put("Đường Tam Tạng", "SUPPORT");
        RACE.put("Đường Tam Tạng", "Phật tộc");
        TITLE.put("Đường Tam Tạng", "Hỗ trợ cứu đội");
        RARITY.put("Đường Tam Tạng", "THUONG");
        PRICE.put("Đường Tam Tạng", 1200);
        LORE.put("Đường Tam Tạng", "Kim Thiền Tử chuyển thế, thánh tăng Đại Đường sang Tây Thiên thỉnh kinh. Tích Trượng phát kim quang cứu độ đồng đội khỏi khổ nạn.");
        WEAPON_NAME.put("Đường Tam Tạng", "Tích Trượng");
        WEAPON_MODEL.put("Đường Tam Tạng", "wpn_tich_truong");
        WEAPON_MATERIAL.put("Đường Tam Tạng", "BLAZE_ROD");
        COLOR.put("Đường Tam Tạng", 0xFFE08A);
        STATS.put("Dao Trì Kim Mẫu", new Stats(3, 4, 4, 3, 4));
        ROLE.put("Dao Trì Kim Mẫu", "Thánh mẫu sinh mệnh");
        ROLE_CODE.put("Dao Trì Kim Mẫu", "SUPPORT");
        RACE.put("Dao Trì Kim Mẫu", "Tiên tộc");
        TITLE.put("Dao Trì Kim Mẫu", "Thánh mẫu sinh mệnh");
        RARITY.put("Dao Trì Kim Mẫu", "TUYET");
        PRICE.put("Dao Trì Kim Mẫu", 9000);
        LORE.put("Dao Trì Kim Mẫu", "Chủ nhân Dao Trì Thánh Địa, mẹ của vạn hoa và suối sống. Bà nắm quy luật sinh mệnh, chuyển hóa HP và Mana để giữ đồng đội đứng vững.");
        WEAPON_NAME.put("Dao Trì Kim Mẫu", "Ngọc Như Ý");
        WEAPON_MODEL.put("Dao Trì Kim Mẫu", "wpn_ngoc_nhu_y");
        WEAPON_MATERIAL.put("Dao Trì Kim Mẫu", "GOLD_NUGGET");
        COLOR.put("Dao Trì Kim Mẫu", 0xFFC2D6);
        STATS.put("Đấu Chiến Thắng Phật", new Stats(5, 4, 2, 5, 5));
        ROLE.put("Đấu Chiến Thắng Phật", "Chiến thần bùng nổ");
        ROLE_CODE.put("Đấu Chiến Thắng Phật", "DPS");
        RACE.put("Đấu Chiến Thắng Phật", "Phật tộc");
        TITLE.put("Đấu Chiến Thắng Phật", "Chiến thần bùng nổ");
        RARITY.put("Đấu Chiến Thắng Phật", "HUYEN");
        PRICE.put("Đấu Chiến Thắng Phật", 12000);
        LORE.put("Đấu Chiến Thắng Phật", "Đấu Chiến Thắng Phật trong hàng Thất Phật, lấy chiến ý làm gốc tu hành. Ba chiêu đầu dọn đường, Tuyệt Kỹ hóa thân vạn quyền với bán kính tăng tới 20m.");
        WEAPON_NAME.put("Đấu Chiến Thắng Phật", "Kim Cương Bửu Xử");
        WEAPON_MODEL.put("Đấu Chiến Thắng Phật", "wpn_buu_xu");
        WEAPON_MATERIAL.put("Đấu Chiến Thắng Phật", "NETHERITE_AXE");
        COLOR.put("Đấu Chiến Thắng Phật", 0xFFB347);
        STATS.put("Quan Thế Âm Bồ Tát", new Stats(2, 5, 5, 3, 3));
        ROLE.put("Quan Thế Âm Bồ Tát", "Bồ tát hộ thế");
        ROLE_CODE.put("Quan Thế Âm Bồ Tát", "SUPPORT");
        RACE.put("Quan Thế Âm Bồ Tát", "Phật tộc");
        TITLE.put("Quan Thế Âm Bồ Tát", "Bồ tát hộ thế");
        RARITY.put("Quan Thế Âm Bồ Tát", "TUYET");
        PRICE.put("Quan Thế Âm Bồ Tát", 7000);
        LORE.put("Quan Thế Âm Bồ Tát", "Đại sĩ Quan Thế Âm nghe tiếng khổ của chúng sinh, lấy cành dương nhỏ cam lồ. Tịnh bình hộ thế, thiên thủ thiên nhãn trấn yêu.");
        WEAPON_NAME.put("Quan Thế Âm Bồ Tát", "Dương Chi Ngọc Tịnh Bình");
        WEAPON_MODEL.put("Quan Thế Âm Bồ Tát", "wpn_duong_chi");
        WEAPON_MATERIAL.put("Quan Thế Âm Bồ Tát", "GLASS_BOTTLE");
        COLOR.put("Quan Thế Âm Bồ Tát", 0xA8F0E0);
        STATS.put("Na Tra", new Stats(5, 3, 3, 4, 4));
        ROLE.put("Na Tra", "Chiến sĩ cơ động");
        ROLE_CODE.put("Na Tra", "DPS");
        RACE.put("Na Tra", "Thần tộc");
        TITLE.put("Na Tra", "Chiến sĩ cơ động");
        RARITY.put("Na Tra", "TUYET");
        PRICE.put("Na Tra", 4500);
        LORE.put("Na Tra", "Tam thái tử Trần Đường Quan, sinh ra từ liên hoa, chân đạp Phong Hỏa Luân. Cơ động bùng nổ, khác biệt với lối đứng đánh của Đấu Chiến Thắng Phật.");
        WEAPON_NAME.put("Na Tra", "Hỏa Tiêm Thương");
        WEAPON_MODEL.put("Na Tra", "wpn_hoa_tiem_thuong");
        WEAPON_MATERIAL.put("Na Tra", "TRIDENT");
        COLOR.put("Na Tra", 0xFF5A3C);
        STATS.put("Ngưu Ma Vương", new Stats(4, 5, 4, 5, 3));
        ROLE.put("Ngưu Ma Vương", "Ma vương thống trị");
        ROLE_CODE.put("Ngưu Ma Vương", "TANK");
        RACE.put("Ngưu Ma Vương", "Yêu tộc");
        TITLE.put("Ngưu Ma Vương", "Ma vương thống trị");
        RARITY.put("Ngưu Ma Vương", "TUYET");
        PRICE.put("Ngưu Ma Vương", 4500);
        LORE.put("Ngưu Ma Vương", "Đại vương Bình Thiên Đại Thánh, huynh đệ kết nghĩa của Tôn Ngộ Không. Thân thể khổng lồ, sức ép cận chiến và uy hiếp vùng rộng.");
        WEAPON_NAME.put("Ngưu Ma Vương", "Hỗn Nguyên Côn");
        WEAPON_MODEL.put("Ngưu Ma Vương", "wpn_hon_nguyen_con");
        WEAPON_MATERIAL.put("Ngưu Ma Vương", "IRON_SPEAR");
        COLOR.put("Ngưu Ma Vương", 0x8B5A2B);
        STATS.put("Cửu Thiên Thần Nữ", new Stats(4, 3, 5, 4, 5));
        ROLE.put("Cửu Thiên Thần Nữ", "Thần nữ huyền thuật");
        ROLE_CODE.put("Cửu Thiên Thần Nữ", "MAGE");
        RACE.put("Cửu Thiên Thần Nữ", "Tiên tộc");
        TITLE.put("Cửu Thiên Thần Nữ", "Thần nữ huyền thuật");
        RARITY.put("Cửu Thiên Thần Nữ", "TUYET");
        PRICE.put("Cửu Thiên Thần Nữ", 7500);
        LORE.put("Cửu Thiên Thần Nữ", "Chín tầng trời Huyền Nữ chưởng quản tinh đấu và âm luật. Thần thuật trận pháp khống chế chiến trường bằng vũ trụ sao và trăng thanh.");
        WEAPON_NAME.put("Cửu Thiên Thần Nữ", "Cửu Tiêu Ngọc Cầm");
        WEAPON_MODEL.put("Cửu Thiên Thần Nữ", "wpn_cuu_tieu_cam");
        WEAPON_MATERIAL.put("Cửu Thiên Thần Nữ", "NOTE_BLOCK");
        COLOR.put("Cửu Thiên Thần Nữ", 0x8FB8FF);
        STATS.put("Sa Ngộ Tịnh", new Stats(3, 5, 4, 3, 2));
        ROLE.put("Sa Ngộ Tịnh", "Sa tăng giữ trận");
        ROLE_CODE.put("Sa Ngộ Tịnh", "TANK");
        RACE.put("Sa Ngộ Tịnh", "Nhân tộc");
        TITLE.put("Sa Ngộ Tịnh", "Sa tăng giữ trận");
        RARITY.put("Sa Ngộ Tịnh", "TUYET");
        PRICE.put("Sa Ngộ Tịnh", 3500);
        LORE.put("Sa Ngộ Tịnh", "Sa Ngộ Tịnh trấn giữ Lưu Sa Hà, gánh nặng hành lý Tây Du. Phòng thủ kiên cố, khống chế địa hình và che chở đồng đội.");
        WEAPON_NAME.put("Sa Ngộ Tịnh", "Hàng Yêu Bảo Trượng");
        WEAPON_MODEL.put("Sa Ngộ Tịnh", "wpn_hang_yeu_truong");
        WEAPON_MATERIAL.put("Sa Ngộ Tịnh", "IRON_SHOVEL");
        COLOR.put("Sa Ngộ Tịnh", 0xC2A67A);
        STATS.put("Vạn Thánh Long Vương", new Stats(4, 4, 4, 5, 4));
        ROLE.put("Vạn Thánh Long Vương", "Long vương thủy triều");
        ROLE_CODE.put("Vạn Thánh Long Vương", "MAGE");
        RACE.put("Vạn Thánh Long Vương", "Long tộc");
        TITLE.put("Vạn Thánh Long Vương", "Long vương thủy triều");
        RARITY.put("Vạn Thánh Long Vương", "TUYET");
        PRICE.put("Vạn Thánh Long Vương", 8000);
        LORE.put("Vạn Thánh Long Vương", "Long vương cai quản vạn hải, hô mưa gọi gió bằng Long Nha. Sức mạnh thủy hệ cuồn cuộn nhấn chìm chiến trường.");
        WEAPON_NAME.put("Vạn Thánh Long Vương", "Thương Hải Long Nha");
        WEAPON_MODEL.put("Vạn Thánh Long Vương", "wpn_long_nha");
        WEAPON_MATERIAL.put("Vạn Thánh Long Vương", "PRISMARINE_SWORD");
        COLOR.put("Vạn Thánh Long Vương", 0x3FC8E8);
        STATS.put("Vạn Thánh Công Chúa", new Stats(3, 4, 5, 3, 4));
        ROLE.put("Vạn Thánh Công Chúa", "Công chúa điều binh");
        ROLE_CODE.put("Vạn Thánh Công Chúa", "SUPPORT");
        RACE.put("Vạn Thánh Công Chúa", "Thần tộc");
        TITLE.put("Vạn Thánh Công Chúa", "Công chúa điều binh");
        RARITY.put("Vạn Thánh Công Chúa", "TUYET");
        PRICE.put("Vạn Thánh Công Chúa", 7500);
        LORE.put("Vạn Thánh Công Chúa", "Công chúa Vạn Thánh cầm quyền trượng thánh quang, chỉ huy chiến trận bằng mệnh lệnh và kết giới. Khác Long Vương ở lối điều phối chiến thuật.");
        WEAPON_NAME.put("Vạn Thánh Công Chúa", "Thánh Quang Quyền Trượng");
        WEAPON_MODEL.put("Vạn Thánh Công Chúa", "wpn_thanh_quang");
        WEAPON_MATERIAL.put("Vạn Thánh Công Chúa", "END_ROD");
        COLOR.put("Vạn Thánh Công Chúa", 0xFFE9A8);
        STATS.put("Nhị Lang Thần Dương Tiễn", new Stats(5, 4, 3, 4, 4));
        ROLE.put("Nhị Lang Thần Dương Tiễn", "Chiến thần truy kích");
        ROLE_CODE.put("Nhị Lang Thần Dương Tiễn", "DPS");
        RACE.put("Nhị Lang Thần Dương Tiễn", "Thần tộc");
        TITLE.put("Nhị Lang Thần Dương Tiễn", "Chiến thần truy kích");
        RARITY.put("Nhị Lang Thần Dương Tiễn", "TUYET");
        PRICE.put("Nhị Lang Thần Dương Tiễn", 5000);
        LORE.put("Nhị Lang Thần Dương Tiễn", "Hiển Thánh Nhị Lang Chân Quân, mở Thiên Nhãn nhìn thấu yêu ma, mang Khiếu Thiên Khuyển truy kích. Đao pháp sắc bén, truy sát không tha.");
        WEAPON_NAME.put("Nhị Lang Thần Dương Tiễn", "Tam Tiêm Lưỡng Nhận Đao");
        WEAPON_MODEL.put("Nhị Lang Thần Dương Tiễn", "wpn_tam_tiem_dao");
        WEAPON_MATERIAL.put("Nhị Lang Thần Dương Tiễn", "IRON_SWORD");
        COLOR.put("Nhị Lang Thần Dương Tiễn", 0xE0F4FF);
        STATS.put("Bạch Long Mã Tiểu Bạch", new Stats(3, 4, 3, 3, 2));
        ROLE.put("Bạch Long Mã Tiểu Bạch", "Long mã hộ tống");
        ROLE_CODE.put("Bạch Long Mã Tiểu Bạch", "SUPPORT");
        RACE.put("Bạch Long Mã Tiểu Bạch", "Long tộc");
        TITLE.put("Bạch Long Mã Tiểu Bạch", "Long mã hộ tống");
        RARITY.put("Bạch Long Mã Tiểu Bạch", "TUYET");
        PRICE.put("Bạch Long Mã Tiểu Bạch", 3500);
        LORE.put("Bạch Long Mã Tiểu Bạch", "Tam thái tử Tây Hải Long Cung hóa Bạch Long Mã cõng Tam Tạng. Nhanh nhẹn hộ tống, tăng tốc và hồi phục cho cả đội.");
        WEAPON_NAME.put("Bạch Long Mã Tiểu Bạch", "Bạch Long Ngọc Kỵ");
        WEAPON_MODEL.put("Bạch Long Mã Tiểu Bạch", "wpn_bach_long_ky");
        WEAPON_MATERIAL.put("Bạch Long Mã Tiểu Bạch", "WHITE_BANNER");
        COLOR.put("Bạch Long Mã Tiểu Bạch", 0xF0F8FF);
        STATS.put("Thiết Phiến Công Chúa", new Stats(5, 2, 4, 4, 4));
        ROLE.put("Thiết Phiến Công Chúa", "Hỏa phong càn quét");
        ROLE_CODE.put("Thiết Phiến Công Chúa", "MAGE");
        RACE.put("Thiết Phiến Công Chúa", "Yêu tộc");
        TITLE.put("Thiết Phiến Công Chúa", "Hỏa phong càn quét");
        RARITY.put("Thiết Phiến Công Chúa", "TUYET");
        PRICE.put("Thiết Phiến Công Chúa", 4000);
        LORE.put("Thiết Phiến Công Chúa", "Công chúa La Sát nữ, chủ nhân Ba Tiêu Phiến quạt bay lửa Hỏa Diệm Sơn. Hỏa phong kết hợp, gây bỏng và cuốn quét diện rộng.");
        WEAPON_NAME.put("Thiết Phiến Công Chúa", "Ba Tiêu Phiến");
        WEAPON_MODEL.put("Thiết Phiến Công Chúa", "wpn_ba_tieu_quat");
        WEAPON_MATERIAL.put("Thiết Phiến Công Chúa", "FEATHER");
        COLOR.put("Thiết Phiến Công Chúa", 0xFF8C42);
        STATS.put("Hồng Hài Nhi", new Stats(4, 2, 3, 5, 3));
        ROLE.put("Hồng Hài Nhi", "Thần đồng tam hỏa");
        ROLE_CODE.put("Hồng Hài Nhi", "MAGE");
        RACE.put("Hồng Hài Nhi", "Yêu tộc");
        TITLE.put("Hồng Hài Nhi", "Thần đồng tam hỏa");
        RARITY.put("Hồng Hài Nhi", "TUYET");
        PRICE.put("Hồng Hài Nhi", 4000);
        LORE.put("Hồng Hài Nhi", "Thánh Anh Đại Vương con Ngưu Ma Vương, tu Tam Muội Chân Hỏa từ lò Bát Quái. Hỏa pháp liên tục, thiêu đốt diện rộng.");
        WEAPON_NAME.put("Hồng Hài Nhi", "Hỏa Tiêm Thương Nhỏ");
        WEAPON_MODEL.put("Hồng Hài Nhi", "wpn_hong_hai_thuong");
        WEAPON_MATERIAL.put("Hồng Hài Nhi", "BLAZE_ROD");
        COLOR.put("Hồng Hài Nhi", 0xFF4D4D);
        STATS.put("Trấn Nguyên Tử Đại Tiên", new Stats(3, 5, 5, 4, 4));
        ROLE.put("Trấn Nguyên Tử Đại Tiên", "Địa tiên trấn núi");
        ROLE_CODE.put("Trấn Nguyên Tử Đại Tiên", "TANK");
        RACE.put("Trấn Nguyên Tử Đại Tiên", "Tiên tộc");
        TITLE.put("Trấn Nguyên Tử Đại Tiên", "Địa tiên trấn núi");
        RARITY.put("Trấn Nguyên Tử Đại Tiên", "TUYET");
        PRICE.put("Trấn Nguyên Tử Đại Tiên", 5000);
        LORE.put("Trấn Nguyên Tử Đại Tiên", "Đại tiên Ngũ Trang Quan, tổ sư Địa Tiên, bạn thân Thái Thượng Lão Quân. Tay áo Càn Khôn thu vạn vật, Nhân Sâm Quả hộ mệnh bất hoại.");
        WEAPON_NAME.put("Trấn Nguyên Tử Đại Tiên", "Phất Trần Địa Tiên");
        WEAPON_MODEL.put("Trấn Nguyên Tử Đại Tiên", "wpn_phat_tran_dia_tien");
        WEAPON_MATERIAL.put("Trấn Nguyên Tử Đại Tiên", "STICK");
        COLOR.put("Trấn Nguyên Tử Đại Tiên", 0xD8C48A);
        STATS.put("Thái Bạch Kim Tinh", new Stats(2, 3, 5, 2, 3));
        ROLE.put("Thái Bạch Kim Tinh", "Tiên sứ điều phối");
        ROLE_CODE.put("Thái Bạch Kim Tinh", "SUPPORT");
        RACE.put("Thái Bạch Kim Tinh", "Tiên tộc");
        TITLE.put("Thái Bạch Kim Tinh", "Tiên sứ điều phối");
        RARITY.put("Thái Bạch Kim Tinh", "TUYET");
        PRICE.put("Thái Bạch Kim Tinh", 3500);
        LORE.put("Thái Bạch Kim Tinh", "Lão tiên Thái Bạch Kim Tinh, sứ giả hòa giải Thiên Đình. Không giỏi sát thương nhưng điều phối, chiếu lệnh và hồi phục cực kỳ hiệu quả.");
        WEAPON_NAME.put("Thái Bạch Kim Tinh", "Thiên Sứ Kim Bảng");
        WEAPON_MODEL.put("Thái Bạch Kim Tinh", "wpn_kim_bang");
        WEAPON_MATERIAL.put("Thái Bạch Kim Tinh", "PAPER");
        COLOR.put("Thái Bạch Kim Tinh", 0xFFFFFF);
        STATS.put("Ngọc Hoàng Đại Đế", new Stats(3, 4, 5, 3, 5));
        ROLE.put("Ngọc Hoàng Đại Đế", "Thiên đế thống lĩnh");
        ROLE_CODE.put("Ngọc Hoàng Đại Đế", "SUPPORT");
        RACE.put("Ngọc Hoàng Đại Đế", "Thần tộc");
        TITLE.put("Ngọc Hoàng Đại Đế", "Thiên đế thống lĩnh");
        RARITY.put("Ngọc Hoàng Đại Đế", "HUYEN");
        PRICE.put("Ngọc Hoàng Đại Đế", 9500);
        LORE.put("Ngọc Hoàng Đại Đế", "Chúa tể Tam Thập Tam Thiên, người đứng đầu Thiên Đình. Uy quyền tối thượng, vừa trấn áp địch vừa cường hóa toàn đội.");
        WEAPON_NAME.put("Ngọc Hoàng Đại Đế", "Thiên Tử Ngọc Khuê");
        WEAPON_MODEL.put("Ngọc Hoàng Đại Đế", "wpn_ngoc_khue");
        WEAPON_MATERIAL.put("Ngọc Hoàng Đại Đế", "GOLD_HOE");
        COLOR.put("Ngọc Hoàng Đại Đế", 0xFFD700);
        STATS.put("Thác Tháp Lý Thiên Vương", new Stats(3, 5, 5, 3, 3));
        ROLE.put("Thác Tháp Lý Thiên Vương", "Thiên vương trấn tháp");
        ROLE_CODE.put("Thác Tháp Lý Thiên Vương", "TANK");
        RACE.put("Thác Tháp Lý Thiên Vương", "Thần tộc");
        TITLE.put("Thác Tháp Lý Thiên Vương", "Thiên vương trấn tháp");
        RARITY.put("Thác Tháp Lý Thiên Vương", "TUYET");
        PRICE.put("Thác Tháp Lý Thiên Vương", 4500);
        LORE.put("Thác Tháp Lý Thiên Vương", "Lý Tịnh, Thiên Vương trấn giữ Thiên Môn, cha của Na Tra. Thất Bảo Kim Lung Tháp vừa che chở vừa trấn áp vạn yêu.");
        WEAPON_NAME.put("Thác Tháp Lý Thiên Vương", "Thất Bảo Kim Lung Tháp");
        WEAPON_MODEL.put("Thác Tháp Lý Thiên Vương", "wpn_kim_lung_thap");
        WEAPON_MATERIAL.put("Thác Tháp Lý Thiên Vương", "IRON_BLOCK");
        COLOR.put("Thác Tháp Lý Thiên Vương", 0xC8A24A);
        STATS.put("Diêm La Vương", new Stats(5, 2, 5, 4, 5));
        ROLE.put("Diêm La Vương", "U minh phán quan");
        ROLE_CODE.put("Diêm La Vương", "MAGE");
        RACE.put("Diêm La Vương", "Quỷ tộc");
        TITLE.put("Diêm La Vương", "U minh phán quan");
        RARITY.put("Diêm La Vương", "TUYET");
        PRICE.put("Diêm La Vương", 8000);
        LORE.put("Diêm La Vương", "Vua cõi âm phán xét sinh tử bằng Sổ Sinh Tử. U minh hỏa và xích hồn giam giữ linh hồn tội nhân.");
        WEAPON_NAME.put("Diêm La Vương", "U Minh Phán Quan Bút");
        WEAPON_MODEL.put("Diêm La Vương", "wpn_phan_quan_but");
        WEAPON_MATERIAL.put("Diêm La Vương", "BLACK_DYE");
        COLOR.put("Diêm La Vương", 0x7A4DB8);
        STATS.put("Địa Tạng Vương Bồ Tát", new Stats(2, 5, 5, 3, 4));
        ROLE.put("Địa Tạng Vương Bồ Tát", "Địa tạng độ thế");
        ROLE_CODE.put("Địa Tạng Vương Bồ Tát", "SUPPORT");
        RACE.put("Địa Tạng Vương Bồ Tát", "Phật tộc");
        TITLE.put("Địa Tạng Vương Bồ Tát", "Địa tạng độ thế");
        RARITY.put("Địa Tạng Vương Bồ Tát", "TUYET");
        PRICE.put("Địa Tạng Vương Bồ Tát", 8500);
        LORE.put("Địa Tạng Vương Bồ Tát", "Đại nguyện \"Địa ngục bất không, thệ bất thành Phật\". Minh châu chiếu đường, độ hồn và hộ trì chúng sinh giữa u minh.");
        WEAPON_NAME.put("Địa Tạng Vương Bồ Tát", "Tích Trượng Minh Châu");
        WEAPON_MODEL.put("Địa Tạng Vương Bồ Tát", "wpn_minh_chau_truong");
        WEAPON_MATERIAL.put("Địa Tạng Vương Bồ Tát", "SEA_LANTERN");
        COLOR.put("Địa Tạng Vương Bồ Tát", 0xFFD27A);
        STATS.put("Hạo Thiên Khuyển", new Stats(5, 2, 4, 5, 3));
        ROLE.put("Hạo Thiên Khuyển", "Thần khuyển truy kích");
        ROLE_CODE.put("Hạo Thiên Khuyển", "DPS");
        RACE.put("Hạo Thiên Khuyển", "Thần tộc");
        TITLE.put("Hạo Thiên Khuyển", "Thần khuyển truy yêu");
        RARITY.put("Hạo Thiên Khuyển", "TUYET");
        PRICE.put("Hạo Thiên Khuyển", 4500);
        LORE.put("Hạo Thiên Khuyển", "Thần khuyển trung thành của Nhị Lang Thần, tinh thông săn đuổi tà ma. Nanh thần cắn xé yêu quái, càng truy kích càng bùng nổ sát thương.");
        WEAPON_NAME.put("Hạo Thiên Khuyển", "Hạo Thiên Thần Nha");
        WEAPON_MODEL.put("Hạo Thiên Khuyển", "wpn_hao_thien_khuyen");
        WEAPON_MATERIAL.put("Hạo Thiên Khuyển", "GOLDEN_SWORD");
        COLOR.put("Hạo Thiên Khuyển", 0xE8B84B);
    }

    public static Stats statsOf(String hero) {
        Stats s = STATS.get(normalizeHero(hero));
        return s == null ? new Stats(1, 1, 1, 1, 3) : s;
    }

    public static String roleOf(String hero) {
        return ROLE.getOrDefault(normalizeHero(hero), "Chưa rõ");
    }

    /** Mã vai trò chuẩn hoá để cân bằng: DPS / TANK / MAGE / SUPPORT. */
    public static String roleCodeOf(String hero) {
        return ROLE_CODE.getOrDefault(normalizeHero(hero), "DPS");
    }

    public static String raceOf(String hero) { return RACE.getOrDefault(normalizeHero(hero), "Nhân tộc"); }
    public static String titleOf(String hero) { return TITLE.getOrDefault(normalizeHero(hero), "Chiến binh Tây Du"); }
    public static String rarityOf(String hero) { return RARITY.getOrDefault(normalizeHero(hero), "THUONG"); }
    public static String rarityLabel(String rarity) {
        if (rarity == null) return "Phàm Phẩm";
        switch (rarity.toUpperCase(Locale.ROOT)) {
            case "MIEN_PHI": return "Khởi Đầu";
            case "THUONG": return "Phàm Phẩm";
            case "HIEM": return "Linh Phẩm";
            case "TUYET": return "Bảo Phẩm";
            case "HUYEN": return "Thần Phẩm";
            default: return rarity;
        }
    }
    /** P46: Tên hiển thị tướng theo độ hiếm — bậc cao có bold, màu cháy/gradient và ký hiệu §k nhấp nháy. */
    public static String styledHeroName(String hero) {
        String h = normalizeHero(hero);
        String rar = rarityOf(h).toUpperCase(Locale.ROOT);
        String icon = rarityIcon(rar);
        return switch (rar) {
            case "HUYEN" -> "§6§k|§r §6§l" + icon + " " + vn.aphongvn.phong.api.TextStyle.gradientHex(h, "#FF6A00", "#FFD700", true) + " §6§l" + icon + " §6§k|";
            case "TUYET" -> "§d§k|§r §d§l" + icon + " " + vn.aphongvn.phong.api.TextStyle.gradientHex(h, "#A855F7", "#F472B6", true) + " §d§l" + icon + " §d§k|";
            case "HIEM" -> vn.aphongvn.phong.api.TextStyle.hexTag("#38BDF8") + icon + " §b" + h;
            default -> "§f" + icon + " " + h;
        };
    }

    /** P46: Độ dài mô tả / chiêu phụ thuộc phẩm chất — tướng càng xịn mô tả càng đầy đặn. */
    public static boolean isDetailedHero(String hero) {
        String r = rarityOf(hero).toUpperCase(Locale.ROOT);
        return "HUYEN".equals(r) || "TUYET".equals(r);
    }

    public static String rarityColor(String rarity) {
        if (rarity == null) return "§f";
        switch (rarity.toUpperCase(Locale.ROOT)) {
            case "MIEN_PHI": return "§a";
            case "THUONG": return "§f";
            case "HIEM": return "§b";
            case "TUYET": return "§d";
            case "HUYEN": return "§6";
            default: return "§f";
        }
    }
    /** Ký hiệu độ hiếm theo L0/L3: • ◆ ▲ ★ ❖ ✦ ♛. */
    public static String rarityIcon(String rarity) {
        if (rarity == null) return "•";
        switch (rarity.toUpperCase(Locale.ROOT)) {
            case "MIEN_PHI": return "◆";
            case "THUONG": return "•";
            case "HIEM": return "▲";
            case "TUYET": return "❖";
            case "HUYEN": return "♛";
            default: return "•";
        }
    }
    /** Mã màu hex legacy độ hiếm theo bảng L0/L3. */
    public static String rarityHexTag(String rarity) {
        if (rarity == null) return "";
        switch (rarity.toUpperCase(Locale.ROOT)) {
            case "MIEN_PHI": return vn.aphongvn.phong.api.TextStyle.hexTag("#34D399");
            case "THUONG": return vn.aphongvn.phong.api.TextStyle.hexTag("#94A3B8");
            case "HIEM": return vn.aphongvn.phong.api.TextStyle.hexTag("#38BDF8");
            case "TUYET": return vn.aphongvn.phong.api.TextStyle.hexTag("#C084FC");
            case "HUYEN": return vn.aphongvn.phong.api.TextStyle.hexTag("#FACC15");
            default: return "";
        }
    }
    public static int priceOf(String hero) { return PRICE.getOrDefault(normalizeHero(hero), 5000); }
    /** Thơ dẫn Tây Du ngắn (2 câu) cho 30 tướng — L3.3. */
    private static final Map<String, String> POEM = new LinkedHashMap<>();
    static {
        POEM.put("Tôn Ngộ Không", "§7‹ §dMột gậy tung trời phá Ngọc Kinh · §dNăm trăm năm đá vẫn anh linh §7›");
        POEM.put("Trư Bát Giới", "§7‹ §dĐinh Ba rền đất dẹp yêu ma · §dBát Giới khoan thai giữ ải nhà §7›");
        POEM.put("Thái Thượng Lão Quân", "§7‹ §dBát Quái Lô hồng luyện Thánh Đan · §dTam Muội Chân Hỏa sáng trời nam §7›");
        POEM.put("Dương Ngọc Hoàn", "§7‹ §dLụa Nghê Thường múa động tiên cung · §dMột khúc Phù Dung cứu thế nhân §7›");
        POEM.put("Phi Thiên", "§7‹ §dTỳ Bà dậy sóng xuyên mây bạc · §dMũi tên ánh sáng trấn Tây Vực §7›");
        POEM.put("Hàng Ma", "§7‹ §dTrượng lửa địa ngục rèn biên thùy · §dHàng Ma Nhân thề diệt tà ma §7›");
        POEM.put("Như Lai", "§7‹ §dMột chưởng Ngũ Chỉ trấn càn khôn · §dKim Thân bất hoại độ chúng sinh §7›");
        POEM.put("Bạch Cốt Phu Nhân", "§7‹ §dBạch Hổ Lĩnh sương xương nghìn năm · §dCốt Trảo gọi mưa khóc hồn ai §7›");
        POEM.put("Lục Nhĩ Mĩ Hầu", "§7‹ §dSáu tai nghe thấu cả trời đất · §dThiết Bổng song hành giống Đại Thánh §7›");
        POEM.put("Đường Tam Tạng", "§7‹ §dKim Thiền chuyển thế vạn dặm Tây · §dTích Trượng kim quang dẫn bước đường §7›");
        POEM.put("Dao Trì Kim Mẫu", "§7‹ §dDao Trì vườn đào thắm quanh năm · §dSương sen cam lồ cứu vạn hoa §7›");
        POEM.put("Đấu Chiến Thắng Phật", "§7‹ §dChiến ý làm gốc chẳng quay đầu · §dBảy Phật tôn danh Đấu Chiến Vương §7›");
        POEM.put("Quan Thế Âm Bồ Tát", "§7‹ §dCành dương nhỏ nước cam lồ thơm · §dNghe tiếng khổ mà cứu khắp nhân gian §7›");
        POEM.put("Na Tra", "§7‹ §dSen vàng nở giữa Trần Đường Quan · §dPhong Hỏa Luân xoay rực thiên nhai §7›");
        POEM.put("Ngưu Ma Vương", "§7‹ §dBình Thiên Đại Thánh chấn non sông · §dCự Phủ gầm vang cả động trời §7›");
        POEM.put("Cửu Thiên Thần Nữ", "§7‹ §dChín tầng trời vọng tiếng tiên âm · §dHuyền Vũ trận pháp khóa vạn quân §7›");
        POEM.put("Sa Ngộ Tịnh", "§7‹ §dLưu Sa Hà sâu chở nặng tình · §dHàng Yêu Trượng chắc đỡ đường Tây §7›");
        POEM.put("Vạn Thánh Long Vương", "§7‹ §dLong Nha gọi mưa động vạn hải · §dThủy triều cuồn cuộn phủ Đông Hải §7›");
        POEM.put("Vạn Thánh Công Chúa", "§7‹ §dQuyền trượng thánh quang chỉ chiến trường · §dKết giới mở rộng giữ quân vương §7›");
        POEM.put("Nhị Lang Thần Dương Tiễn", "§7‹ §dThiên Nhãn mở soi thấu yêu ma · §dTam Tiêm Đao thề trấn Tam Sơn §7›");
        POEM.put("Bạch Long Mã Tiểu Bạch", "§7‹ §dTây Hải long vương hóa thánh câu · §dCõng Tam Tạng vượt ải Tây Thiên §7›");
        POEM.put("Thiết Phiến Công Chúa", "§7‹ §dBa Tiêu Phiến quạt lửa Hỏa Diệm · §dCông chúa La Sát giữ gia nghiêm §7›");
        POEM.put("Hồng Hài Nhi", "§7‹ §dThánh Anh Đại Vương tung lửa hồng · §dTam Muội Chân Hỏa thiêu càn khôn §7›");
        POEM.put("Trấn Nguyên Tử Đại Tiên", "§7‹ §dNgũ Trang Quan tay áo Càn Khôn · §dMột cây Nhân Sâm thắng vạn binh §7›");
        POEM.put("Thái Bạch Kim Tinh", "§7‹ §dSứ giả hòa giải giữa Trời cao · §dThái Bạch Kim Tinh lòng hanh thông §7›");
        POEM.put("Ngọc Hoàng Đại Đế", "§7‹ §dTam Thập Tam Thiên chúa tể ngôi · §dThiên Uy Chưởng lệnh trấn vạn tiên §7›");
        POEM.put("Thác Tháp Lý Thiên Vương", "§7‹ §dKim Lung Tháp giữ trấn Thiên Môn · §dLý Tịnh uy danh thất bảo trầm §7›");
        POEM.put("Diêm La Vương", "§7‹ §dSổ Sinh Tử phán rõ ân oan · §dU Minh Điện ngọn lửa soi hồn §7›");
        POEM.put("Địa Tạng Vương Bồ Tát", "§7‹ §dĐịa ngục chưa không thề chưa Thành Phật · §dMinh Châu soi đường độ vạn hồn §7›");
        POEM.put("Hạo Thiên Khuyển", "§7‹ §dNanh thần xé gió đuổi tà ma · §dThần khuyển trung thành giữ Nhị Lang §7›");
    }
    public static String poemOf(String hero) { return POEM.getOrDefault(normalizeHero(hero), ""); }

    public static String loreOf(String hero) { return LORE.getOrDefault(normalizeHero(hero), ""); }
    public static String weaponNameOf(String hero) { return WEAPON_NAME.getOrDefault(normalizeHero(hero), "Vũ khí Tây Du"); }
    public static String weaponModelOf(String hero) { return WEAPON_MODEL.getOrDefault(normalizeHero(hero), ""); }
    public static String weaponMaterialOf(String hero) { return WEAPON_MATERIAL.getOrDefault(normalizeHero(hero), "STICK"); }
    public static int colorOf(String hero) { return COLOR.getOrDefault(normalizeHero(hero), 0xFFD76A); }
    public static boolean isStarterHero(String hero) { return priceOf(hero) <= 0; }

    public static String statBar(int value) {
        int v = Math.max(0, Math.min(5, value));
        return (v > 0 ? "§a" + "■".repeat(v) : "") + (v < 5 ? "§8" + "□".repeat(5 - v) : "");
    }

    public static java.util.List<String> statLines(String hero) {
        Stats s = statsOf(hero);
        return List.of(
                "§6⚔ §7Công: " + statBar(s.atk) + " §f" + s.atk + "§8/5",
                "§6⛨ §7Thủ: " + statBar(s.def) + " §f" + s.def + "§8/5",
                "§6✦ §7Khống chế: " + statBar(s.cc) + " §f" + s.cc + "§8/5",
                "§6◆ §7Dọn quái: " + statBar(s.mob) + " §f" + s.mob + "§8/5",
                "§6◈ §7Độ khó: " + statBar(s.diff) + " §f" + s.diff + "§8/5"
        );
    }

    public static String stripAccents(String s) {
        if (s == null) return "";
        String n = java.text.Normalizer.normalize(s.toLowerCase(Locale.ROOT), java.text.Normalizer.Form.NFD);
        return n.replaceAll("\\p{M}", "");
    }

    public static String resolveHero(String raw) {
        if (raw == null) return null;
        String t = raw.trim();
        if (t.isEmpty()) return null;
        try {
            int idx = Integer.parseInt(t);
            if (idx >= 1 && idx <= HEROES.size()) return HEROES.get(idx - 1);
            return null;
        } catch (NumberFormatException ignored) {}
        String norm = stripAccents(t);
        for (String h : HEROES) {
            if (stripAccents(h).equals(norm)) return h;
        }
        for (String h : HEROES) {
            if (stripAccents(h).contains(norm)) return h;
        }
        return null;
    }
}
