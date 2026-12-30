package vn.tntd.skills;

import org.bukkit.Material;

import java.util.LinkedHashMap;
import java.util.Map;

/** Danh mục 30 tướng × 4 chiêu (120 ID) + vũ khí + màu VFX (đồng bộ HeroCatalog + SkillSpecs). */
public final class SkillCatalog {

    private SkillCatalog() {}

    public static final class Skill {
        public final String id;
        public final int slot;
        public final String label;
        public Skill(String id, int slot, String label) {
            this.id = id; this.slot = slot; this.label = label;
        }
    }

    public static final String[] HERO_ORDER = {
            "Tôn Ngộ Không", "Trư Bát Giới", "Thái Thượng Lão Quân", "Dương Ngọc Hoàn",
            "Phi Thiên", "Hàng Ma", "Như Lai", "Bạch Cốt Phu Nhân",
            "Lục Nhĩ Mĩ Hầu", "Đường Tam Tạng", "Dao Trì Kim Mẫu", "Đấu Chiến Thắng Phật",
            "Quan Thế Âm Bồ Tát", "Na Tra", "Ngưu Ma Vương", "Cửu Thiên Thần Nữ",
            "Sa Ngộ Tịnh", "Vạn Thánh Long Vương", "Vạn Thánh Công Chúa", "Nhị Lang Thần Dương Tiễn",
            "Bạch Long Mã Tiểu Bạch", "Thiết Phiến Công Chúa", "Hồng Hài Nhi", "Trấn Nguyên Tử Đại Tiên",
            "Thái Bạch Kim Tinh", "Ngọc Hoàng Đại Đế", "Thác Tháp Lý Thiên Vương", "Diêm La Vương",
            "Địa Tạng Vương Bồ Tát", "Hạo Thiên Khuyển"
    };

    public static final String[] WEAPON_ORDER = {
            "Gậy Như Ý", "Đinh Ba", "Phất Trần", "Lụa Nghê Thường",
            "Tỳ Bà", "Hàng Ma Trượng", "Kim Liên", "Cốt Trảo",
            "Thiết Bổng", "Tích Trượng", "Ngọc Như Ý", "Kim Cương Bửu Xử",
            "Dương Chi Ngọc Tịnh Bình", "Hỏa Tiêm Thương", "Hỗn Nguyên Côn", "Cửu Tiêu Ngọc Cầm",
            "Hàng Yêu Bảo Trượng", "Thương Hải Long Nha", "Thánh Quang Quyền Trượng", "Tam Tiêm Lưỡng Nhận Đao",
            "Bạch Long Ngọc Kỵ", "Ba Tiêu Phiến", "Hỏa Tiêm Thương Nhỏ", "Phất Trần Địa Tiên",
            "Thiên Sứ Kim Bảng", "Thiên Tử Ngọc Khuê", "Thất Bảo Kim Lung Tháp", "U Minh Phán Quan Bút",
            "Tích Trượng Minh Châu", "Hạo Thiên Thần Nha"
    };

    public static final Material[] WEAPON_MATERIAL = {
            Material.GOLDEN_HOE, Material.IRON_HOE, Material.STICK, Material.STRING,
            Material.CROSSBOW, Material.IRON_SHOVEL, Material.LILY_PAD, Material.BONE,
            Material.IRON_AXE, Material.BLAZE_ROD, Material.GOLD_NUGGET, Material.NETHERITE_AXE,
            Material.GLASS_BOTTLE, Material.TRIDENT, Material.STICK, Material.NOTE_BLOCK,
            Material.IRON_SHOVEL, Material.PRISMARINE_SHARD, Material.END_ROD, Material.IRON_SWORD,
            Material.WHITE_BANNER, Material.FEATHER, Material.BLAZE_ROD, Material.STICK,
            Material.PAPER, Material.GOLDEN_HOE, Material.IRON_BLOCK, Material.BLACK_DYE,
            Material.SEA_LANTERN, Material.GOLDEN_SWORD
    };

    public static final int[] HERO_COLOR = {
            0xFFD76A, 0x7ED957, 0x9B7BE8, 0xFF8AB8,
            0x5FD8FF, 0xD9482F, 0xFFF2B0, 0xE0E0E0,
            0xB0B0B0, 0xFFE08A, 0xFFC2D6, 0xFFB347,
            0xA8F0E0, 0xFF5A3C, 0x8B5A2B, 0x8FB8FF,
            0xC2A67A, 0x3FC8E8, 0xFFE9A8, 0xE0F4FF,
            0xF0F8FF, 0xFF8C42, 0xFF4D4D, 0xD8C48A,
            0xFFFFFF, 0xFFD700, 0xC8A24A, 0x7A4DB8,
            0xFFD27A, 0xE8B84B
    };

    private static final Map<String, Skill[]> SKILLS = new LinkedHashMap<>();
    private static final Map<String, String> LABELS = new LinkedHashMap<>();
    private static final Map<String, String> WEAPON_MODELS = new LinkedHashMap<>();

    static {
        label("TNTD_TonNgoKhong_KimCoBong", "Kim Cô Bổng");
        label("TNTD_TonNgoKhong_CanDauVan", "Cân Đẩu Vân");
        label("TNTD_TonNgoKhong_HoaNhanKimTinh", "Hỏa Nhãn Kim Tinh");
        label("TNTD_TonNgoKhong_DaiNaoThienCung", "Đại Náo Thiên Cung");
        label("TNTD_TruBatGioi_DinhBaDapDat", "Đinh Ba Đập Đất");
        label("TNTD_TruBatGioi_KhieuKhich", "Khiêu Khích");
        label("TNTD_TruBatGioi_AnNoHoiSuc", "Ăn No Hồi Sức");
        label("TNTD_TruBatGioi_ThienBongNguyenSoai", "Thiên Bồng Nguyên Soái");
        label("TNTD_LaoQuan_TamMuoiChanHoa", "Tam Muội Chân Hỏa");
        label("TNTD_LaoQuan_BatQuaiLo", "Bát Quái Lô");
        label("TNTD_LaoQuan_KimDanHoThe", "Kim Đan Hộ Thể");
        label("TNTD_LaoQuan_ThienHoaLuyenDan", "Thiên Hỏa Luyện Đan");
        label("TNTD_NgocHoan_PhuDungTanVu", "Phù Dung Tán Vũ");
        label("TNTD_NgocHoan_HongNhanKhuc", "Hồng Nhan Khúc");
        label("TNTD_NgocHoan_HoaVuKinhHong", "Hoa Vũ Kinh Hồng");
        label("TNTD_NgocHoan_ThienNuGiangThe", "Thiên Nữ Giáng Thế");
        label("TNTD_PhiThien_PhiThienLienKich", "Phi Thiên Liên Kích");
        label("TNTD_PhiThien_VuDieuPhiThien", "Vũ Điệu Phi Thiên");
        label("TNTD_PhiThien_LuaTroiXuyenVan", "Lửa Trời Xuyên Vân");
        label("TNTD_PhiThien_ThienYVoPhung", "Thiên Y Vô Phùng");
        label("TNTD_HangMa_HangMaHoaChuong", "Hàng Ma Hỏa Chưởng");
        label("TNTD_HangMa_LuaDiaNguc", "Lửa Địa Ngục");
        label("TNTD_HangMa_ThieuDotHuyetMach", "Thiêu Đốt Huyết Mạch");
        label("TNTD_HangMa_DaiHoaThieuThien", "Đại Hỏa Thiêu Thiên");
        label("TNTD_NhuLai_PhatQuangPhoChieu", "Phật Quang Phổ Chiếu");
        label("TNTD_NhuLai_KimThanBatHoai", "Kim Thân Bất Hoại");
        label("TNTD_NhuLai_NguChiSon", "Ngũ Chỉ Sơn");
        label("TNTD_NhuLai_ThienPhatGiangThe", "Thiên Phật Giáng Thế");
        label("TNTD_BachCot_XuongTrangTrao", "Xương Trắng Trào");
        label("TNTD_BachCot_HutHon", "Hút Hồn");
        label("TNTD_BachCot_ThiKhiLanTran", "Thi Khí Lan Tràn");
        label("TNTD_BachCot_VanCotHoaSinh", "Vạn Cốt Hóa Sinh");
        label("TNTD_LucNhi_LinhNhiThinhPhong", "Linh Nhĩ Thính Phong");
        label("TNTD_LucNhi_PhanThanAoAnh", "Phân Thân Ảo Ảnh");
        label("TNTD_LucNhi_HauQuyenLienHoan", "Hầu Quyền Liên Hoàn");
        label("TNTD_LucNhi_LucNhiChanThien", "Lục Nhĩ Chấn Thiên");
        label("TNTD_TamTang_KimCoChu", "Kim Cô Chú");
        label("TNTD_TamTang_NiemKinhHoiSinh", "Niệm Kinh Hồi Sinh");
        label("TNTD_TamTang_CaSaBaoHo", "Cà Sa Bảo Hộ");
        label("TNTD_TamTang_PhatQuangDoThe", "Phật Quang Độ Thế");
        label("TNTD_KimMau_SuongSenHoiSinh", "Sương Sen Hồi Sinh");
        label("TNTD_KimMau_DaoTienBatLao", "Đào Tiên Bất Lão");
        label("TNTD_KimMau_HoanMenhCanKhon", "Hoán Mệnh Càn Khôn");
        label("TNTD_KimMau_VanHoaThanhMau", "Vạn Hoa Thánh Mẫu");
        label("TNTD_DauChien_PhaVanQuyen", "Phá Vân Quyền");
        label("TNTD_DauChien_BoChienVan", "Bộ Chiến Vân");
        label("TNTD_DauChien_ThangPhatAn", "Thắng Phật Ấn");
        label("TNTD_DauChien_DaiChienPhatThien", "Đại Chiến Thắng Phật Thiên");
        label("TNTD_QuanAm_CamLoPhoTu", "Cam Lồ Phổ Tứ");
        label("TNTD_QuanAm_TinhBinhHoThe", "Tịnh Bình Hộ Thế");
        label("TNTD_QuanAm_LienHoaTranHon", "Liên Hoa Trấn Hồn");
        label("TNTD_QuanAm_ThienThuDoThe", "Thiên Thủ Thiên Nhãn Độ Thế");
        label("TNTD_NaTra_PhongHoaThuong", "Phong Hỏa Thương");
        label("TNTD_NaTra_PhongHoaLuan", "Phong Hỏa Luân");
        label("TNTD_NaTra_CanKhonVong", "Càn Khôn Vòng");
        label("TNTD_NaTra_TamDauLucTy", "Tam Đầu Lục Tỷ Hóa Thân");
        label("TNTD_NguuMa_CuPhuTranDia", "Cự Phủ Trấn Địa");
        label("TNTD_NguuMa_MaNguuGam", "Ma Ngưu Gầm");
        label("TNTD_NguuMa_BatDongMaThan", "Bất Động Ma Thân");
        label("TNTD_NguuMa_VanThuTrieuTay", "Vạn Thú Triều Tây");
        label("TNTD_CuuThien_TienAmKhuc", "Tiên Âm Khúc");
        label("TNTD_CuuThien_HuyenVuTran", "Huyền Vũ Trận");
        label("TNTD_CuuThien_ThanQuangHoThe", "Thần Quang Hộ Thể");
        label("TNTD_CuuThien_CuuThienNgocVuc", "Cửu Thiên Ngọc Vực");
        label("TNTD_SaNgo_KhangYeuTruong", "Hàng Yêu Trượng");
        label("TNTD_SaNgo_SaMacCanBuoc", "Sa Mạc Cản Bước");
        label("TNTD_SaNgo_ThuyGioiTinhTho", "Thủy Giới Tịnh Thổ");
        label("TNTD_SaNgo_KimThanLaHan", "Kim Thân La Hán");
        label("TNTD_LongVuong_LongTucThuyTrieu", "Long Tức Thủy Triều");
        label("TNTD_LongVuong_BangGiapLongLan", "Băng Giáp Long Lân");
        label("TNTD_LongVuong_LoiDienLongChau", "Lôi Điện Long Châu");
        label("TNTD_LongVuong_VanThanhLongHai", "Vạn Thánh Long Hải");
        label("TNTD_CongChua_ThanhAnChiHuy", "Thánh Ấn Chỉ Huy");
        label("TNTD_CongChua_ChienThuatDieuBinh", "Chiến Thuật Điều Binh");
        label("TNTD_CongChua_ThanQuyenCuuVien", "Thần Quyền Cứu Viện");
        label("TNTD_CongChua_VanThanhQuangMinhGioi", "Vạn Thánh Quang Minh Giới");
        label("TNTD_NhiLang_ThienNhanTram", "Thiên Nhãn Trảm");
        label("TNTD_NhiLang_KhieuThienKhuyen", "Khiếu Thiên Khuyển");
        label("TNTD_NhiLang_PhucMaTamDao", "Phục Ma Tam Đao");
        label("TNTD_NhiLang_PhapTuongNhiLang", "Pháp Tướng Nhị Lang");
        label("TNTD_BachLong_LongVanDap", "Long Vân Đạp");
        label("TNTD_BachLong_HoTongThanQuang", "Hộ Tống Thần Quang");
        label("TNTD_BachLong_ThanhLongCamLo", "Thanh Long Cam Lồ");
        label("TNTD_BachLong_BachLongHangThe", "Bạch Long Hàng Thế");
        label("TNTD_ThietPhien_PhienHoa", "Phiến Hỏa");
        label("TNTD_ThietPhien_CuongPhongPhien", "Cuồng Phong Phiến");
        label("TNTD_ThietPhien_HoaDiemSonAn", "Hỏa Diệm Sơn Ấn");
        label("TNTD_ThietPhien_BaTieuHoaLongPhong", "Ba Tiêu Hỏa Long Phong");
        label("TNTD_HongHai_TamMuoiHoaCau", "Tam Muội Hỏa Cầu");
        label("TNTD_HongHai_HoaXaLuot", "Hỏa Xa Lướt");
        label("TNTD_HongHai_TamMuoiChanHoaAn", "Tam Muội Chân Hỏa Ấn");
        label("TNTD_HongHai_TamMuoiLuyenNguc", "Tam Muội Luyện Ngục");
        label("TNTD_TranNguyen_DiaTienTranTho", "Địa Tiên Trấn Thổ");
        label("TNTD_TranNguyen_CanKhonTuLy", "Càn Khôn Tụ Lý");
        label("TNTD_TranNguyen_NhanSamQuaHoMenh", "Nhân Sâm Quả Hộ Mệnh");
        label("TNTD_TranNguyen_DiaTienTranSon", "Địa Tiên Trấn Sơn");
        label("TNTD_ThaiBach_TienSuChieu", "Tiên Sứ Chiếu");
        label("TNTD_ThaiBach_LoDanTienQuang", "Lộ Dẫn Tiên Quang");
        label("TNTD_ThaiBach_NgocChiDieuHoa", "Ngọc Chỉ Điều Hòa");
        label("TNTD_ThaiBach_ThienDinhChieuLenh", "Thiên Đình Chiếu Lệnh");
        label("TNTD_NgocHoang_ThienUyChuong", "Thiên Uy Chưởng");
        label("TNTD_NgocHoang_ThienDinhPhapLenh", "Thiên Đình Pháp Lệnh");
        label("TNTD_NgocHoang_VanTienTrieuBai", "Vạn Tiên Triều Bái");
        label("TNTD_NgocHoang_ThienDeGiangLam", "Thiên Đế Giáng Lâm");
        label("TNTD_LyThienVuong_ThapTran", "Tháp Trấn");
        label("TNTD_LyThienVuong_KimLungHoSThan", "Kim Lung Hộ Thân");
        label("TNTD_LyThienVuong_ThatBaoTranYeu", "Thất Bảo Trấn Yêu");
        label("TNTD_LyThienVuong_ThienVuongHangMa", "Thiên Vương Hàng Ma");
        label("TNTD_DiemLa_DiemHoaChuong", "Diêm Hỏa Chưởng");
        label("TNTD_DiemLa_SoSinhTu", "Sổ Sinh Tử");
        label("TNTD_DiemLa_HonXich", "Hồn Xích");
        label("TNTD_DiemLa_UminhThamPhan", "U Minh Thẩm Phán");
        label("TNTD_DiaTang_MinhChauChieuDuong", "Minh Châu Chiếu Đường");
        label("TNTD_DiaTang_DiaNgucBatKhong", "Địa Ngục Bất Không");
        label("TNTD_DiaTang_DoHonLien", "Độ Hồn Liên");
        label("TNTD_DiaTang_DiaTangDoThe", "Địa Tạng Độ Thế");
        label("TNTD_HaoThien_CanhGiacThienNha", "Cảnh Giác Thiên Nha");
        label("TNTD_HaoThien_KhaiThienTruyAn", "Khai Thiên Truy Ấn");
        label("TNTD_HaoThien_ThienKhuyenPhongBao", "Thiên Khuyển Phong Bạo");
        label("TNTD_HaoThien_HaoThienThienKhuyen", "Hạo Thiên Thần Khuyển");
        put("Tôn Ngộ Không", "TNTD_TonNgoKhong_KimCoBong", "TNTD_TonNgoKhong_CanDauVan", "TNTD_TonNgoKhong_HoaNhanKimTinh", "TNTD_TonNgoKhong_DaiNaoThienCung");
        put("Trư Bát Giới", "TNTD_TruBatGioi_DinhBaDapDat", "TNTD_TruBatGioi_KhieuKhich", "TNTD_TruBatGioi_AnNoHoiSuc", "TNTD_TruBatGioi_ThienBongNguyenSoai");
        put("Thái Thượng Lão Quân", "TNTD_LaoQuan_TamMuoiChanHoa", "TNTD_LaoQuan_BatQuaiLo", "TNTD_LaoQuan_KimDanHoThe", "TNTD_LaoQuan_ThienHoaLuyenDan");
        put("Dương Ngọc Hoàn", "TNTD_NgocHoan_PhuDungTanVu", "TNTD_NgocHoan_HongNhanKhuc", "TNTD_NgocHoan_HoaVuKinhHong", "TNTD_NgocHoan_ThienNuGiangThe");
        put("Phi Thiên", "TNTD_PhiThien_PhiThienLienKich", "TNTD_PhiThien_VuDieuPhiThien", "TNTD_PhiThien_LuaTroiXuyenVan", "TNTD_PhiThien_ThienYVoPhung");
        put("Hàng Ma", "TNTD_HangMa_HangMaHoaChuong", "TNTD_HangMa_LuaDiaNguc", "TNTD_HangMa_ThieuDotHuyetMach", "TNTD_HangMa_DaiHoaThieuThien");
        put("Như Lai", "TNTD_NhuLai_PhatQuangPhoChieu", "TNTD_NhuLai_KimThanBatHoai", "TNTD_NhuLai_NguChiSon", "TNTD_NhuLai_ThienPhatGiangThe");
        put("Bạch Cốt Phu Nhân", "TNTD_BachCot_XuongTrangTrao", "TNTD_BachCot_HutHon", "TNTD_BachCot_ThiKhiLanTran", "TNTD_BachCot_VanCotHoaSinh");
        put("Lục Nhĩ Mĩ Hầu", "TNTD_LucNhi_LinhNhiThinhPhong", "TNTD_LucNhi_PhanThanAoAnh", "TNTD_LucNhi_HauQuyenLienHoan", "TNTD_LucNhi_LucNhiChanThien");
        put("Đường Tam Tạng", "TNTD_TamTang_KimCoChu", "TNTD_TamTang_NiemKinhHoiSinh", "TNTD_TamTang_CaSaBaoHo", "TNTD_TamTang_PhatQuangDoThe");
        put("Dao Trì Kim Mẫu", "TNTD_KimMau_SuongSenHoiSinh", "TNTD_KimMau_DaoTienBatLao", "TNTD_KimMau_HoanMenhCanKhon", "TNTD_KimMau_VanHoaThanhMau");
        put("Đấu Chiến Thắng Phật", "TNTD_DauChien_PhaVanQuyen", "TNTD_DauChien_BoChienVan", "TNTD_DauChien_ThangPhatAn", "TNTD_DauChien_DaiChienPhatThien");
        put("Quan Thế Âm Bồ Tát", "TNTD_QuanAm_CamLoPhoTu", "TNTD_QuanAm_TinhBinhHoThe", "TNTD_QuanAm_LienHoaTranHon", "TNTD_QuanAm_ThienThuDoThe");
        put("Na Tra", "TNTD_NaTra_PhongHoaThuong", "TNTD_NaTra_PhongHoaLuan", "TNTD_NaTra_CanKhonVong", "TNTD_NaTra_TamDauLucTy");
        put("Ngưu Ma Vương", "TNTD_NguuMa_CuPhuTranDia", "TNTD_NguuMa_MaNguuGam", "TNTD_NguuMa_BatDongMaThan", "TNTD_NguuMa_VanThuTrieuTay");
        put("Cửu Thiên Thần Nữ", "TNTD_CuuThien_TienAmKhuc", "TNTD_CuuThien_HuyenVuTran", "TNTD_CuuThien_ThanQuangHoThe", "TNTD_CuuThien_CuuThienNgocVuc");
        put("Sa Ngộ Tịnh", "TNTD_SaNgo_KhangYeuTruong", "TNTD_SaNgo_SaMacCanBuoc", "TNTD_SaNgo_ThuyGioiTinhTho", "TNTD_SaNgo_KimThanLaHan");
        put("Vạn Thánh Long Vương", "TNTD_LongVuong_LongTucThuyTrieu", "TNTD_LongVuong_BangGiapLongLan", "TNTD_LongVuong_LoiDienLongChau", "TNTD_LongVuong_VanThanhLongHai");
        put("Vạn Thánh Công Chúa", "TNTD_CongChua_ThanhAnChiHuy", "TNTD_CongChua_ChienThuatDieuBinh", "TNTD_CongChua_ThanQuyenCuuVien", "TNTD_CongChua_VanThanhQuangMinhGioi");
        put("Nhị Lang Thần Dương Tiễn", "TNTD_NhiLang_ThienNhanTram", "TNTD_NhiLang_KhieuThienKhuyen", "TNTD_NhiLang_PhucMaTamDao", "TNTD_NhiLang_PhapTuongNhiLang");
        put("Bạch Long Mã Tiểu Bạch", "TNTD_BachLong_LongVanDap", "TNTD_BachLong_HoTongThanQuang", "TNTD_BachLong_ThanhLongCamLo", "TNTD_BachLong_BachLongHangThe");
        put("Thiết Phiến Công Chúa", "TNTD_ThietPhien_PhienHoa", "TNTD_ThietPhien_CuongPhongPhien", "TNTD_ThietPhien_HoaDiemSonAn", "TNTD_ThietPhien_BaTieuHoaLongPhong");
        put("Hồng Hài Nhi", "TNTD_HongHai_TamMuoiHoaCau", "TNTD_HongHai_HoaXaLuot", "TNTD_HongHai_TamMuoiChanHoaAn", "TNTD_HongHai_TamMuoiLuyenNguc");
        put("Trấn Nguyên Tử Đại Tiên", "TNTD_TranNguyen_DiaTienTranTho", "TNTD_TranNguyen_CanKhonTuLy", "TNTD_TranNguyen_NhanSamQuaHoMenh", "TNTD_TranNguyen_DiaTienTranSon");
        put("Thái Bạch Kim Tinh", "TNTD_ThaiBach_TienSuChieu", "TNTD_ThaiBach_LoDanTienQuang", "TNTD_ThaiBach_NgocChiDieuHoa", "TNTD_ThaiBach_ThienDinhChieuLenh");
        put("Ngọc Hoàng Đại Đế", "TNTD_NgocHoang_ThienUyChuong", "TNTD_NgocHoang_ThienDinhPhapLenh", "TNTD_NgocHoang_VanTienTrieuBai", "TNTD_NgocHoang_ThienDeGiangLam");
        put("Thác Tháp Lý Thiên Vương", "TNTD_LyThienVuong_ThapTran", "TNTD_LyThienVuong_KimLungHoSThan", "TNTD_LyThienVuong_ThatBaoTranYeu", "TNTD_LyThienVuong_ThienVuongHangMa");
        put("Diêm La Vương", "TNTD_DiemLa_DiemHoaChuong", "TNTD_DiemLa_SoSinhTu", "TNTD_DiemLa_HonXich", "TNTD_DiemLa_UminhThamPhan");
        put("Địa Tạng Vương Bồ Tát", "TNTD_DiaTang_MinhChauChieuDuong", "TNTD_DiaTang_DiaNgucBatKhong", "TNTD_DiaTang_DoHonLien", "TNTD_DiaTang_DiaTangDoThe");
        put("Hạo Thiên Khuyển", "TNTD_HaoThien_CanhGiacThienNha", "TNTD_HaoThien_KhaiThienTruyAn", "TNTD_HaoThien_ThienKhuyenPhongBao", "TNTD_HaoThien_HaoThienThienKhuyen");
        WEAPON_MODELS.put("Tôn Ngộ Không", "wpn_ruyi_jingu_bang");
        WEAPON_MODELS.put("Trư Bát Giới", "wpn_dinh_ba");
        WEAPON_MODELS.put("Thái Thượng Lão Quân", "wpn_bat_qua_lo");
        WEAPON_MODELS.put("Dương Ngọc Hoàn", "wpn_lua_nghe_thuong");
        WEAPON_MODELS.put("Phi Thiên", "wpn_ty_ba");
        WEAPON_MODELS.put("Hàng Ma", "wpn_hang_ma_truong");
        WEAPON_MODELS.put("Như Lai", "wpn_kim_lien");
        WEAPON_MODELS.put("Bạch Cốt Phu Nhân", "wpn_cot_trao");
        WEAPON_MODELS.put("Lục Nhĩ Mĩ Hầu", "wpn_thiet_bong");
        WEAPON_MODELS.put("Đường Tam Tạng", "wpn_tich_truong");
        WEAPON_MODELS.put("Dao Trì Kim Mẫu", "wpn_ngoc_nhu_y");
        WEAPON_MODELS.put("Đấu Chiến Thắng Phật", "wpn_buu_xu");
        WEAPON_MODELS.put("Quan Thế Âm Bồ Tát", "wpn_duong_chi");
        WEAPON_MODELS.put("Na Tra", "wpn_hoa_tiem_thuong");
        WEAPON_MODELS.put("Ngưu Ma Vương", "wpn_hon_nguyen_con");
        WEAPON_MODELS.put("Cửu Thiên Thần Nữ", "wpn_cuu_tieu_cam");
        WEAPON_MODELS.put("Sa Ngộ Tịnh", "wpn_hang_yeu_truong");
        WEAPON_MODELS.put("Vạn Thánh Long Vương", "wpn_long_nha");
        WEAPON_MODELS.put("Vạn Thánh Công Chúa", "wpn_thanh_quang");
        WEAPON_MODELS.put("Nhị Lang Thần Dương Tiễn", "wpn_tam_tiem_dao");
        WEAPON_MODELS.put("Bạch Long Mã Tiểu Bạch", "wpn_bach_long_ky");
        WEAPON_MODELS.put("Thiết Phiến Công Chúa", "wpn_ba_tieu_quat");
        WEAPON_MODELS.put("Hồng Hài Nhi", "wpn_hong_hai_thuong");
        WEAPON_MODELS.put("Trấn Nguyên Tử Đại Tiên", "wpn_phat_tran_dia_tien");
        WEAPON_MODELS.put("Thái Bạch Kim Tinh", "wpn_kim_bang");
        WEAPON_MODELS.put("Ngọc Hoàng Đại Đế", "wpn_ngoc_khue");
        WEAPON_MODELS.put("Thác Tháp Lý Thiên Vương", "wpn_kim_lung_thap");
        WEAPON_MODELS.put("Diêm La Vương", "wpn_phan_quan_but");
        WEAPON_MODELS.put("Địa Tạng Vương Bồ Tát", "wpn_minh_chau_truong");
        WEAPON_MODELS.put("Hạo Thiên Khuyển", "wpn_hao_thien_khuyen");
    }

    private static void put(String hero, String... ids) {
        Skill[] arr = new Skill[ids.length];
        for (int i = 0; i < ids.length; i++) {
            arr[i] = new Skill(ids[i], i + 1, labelOf(ids[i]));
        }
        SKILLS.put(hero, arr);
    }

    private static void label(String id, String vi) { LABELS.put(id, vi); }

    public static String labelOf(String skillId) {
        if (skillId == null) return "";
        String mapped = LABELS.get(skillId);
        if (mapped != null) return mapped;
        String s = skillId;
        int i = s.indexOf('_', 4);
        int j = i < 0 ? -1 : s.indexOf('_', i + 1);
        if (j > 0) s = s.substring(j + 1);
        return s.replaceAll("([a-z])([A-Z])", "$1 $2");
    }

    public static Skill[] skillsOf(String hero) {
        if (hero == null) return null;
        String normalized = hero;
        if (normalized.equals("Hằng Ma")) normalized = "Hàng Ma";
        if (normalized.equals("Lục Nhĩ")) normalized = "Lục Nhĩ Mĩ Hầu";
        return SKILLS.get(normalized);
    }

    public static int heroIndex(String hero) {
        for (int i = 0; i < HERO_ORDER.length; i++) {
            if (HERO_ORDER[i].equals(hero)) return i;
        }
        return 0;
    }

    public static String weaponOf(String hero) { return WEAPON_ORDER[heroIndex(hero)]; }
    public static Material weaponMaterial(String hero) { return WEAPON_MATERIAL[heroIndex(hero)]; }
    public static int colorOf(String hero) { return HERO_COLOR[heroIndex(hero)]; }
    public static String weaponModelOf(String hero) { return WEAPON_MODELS.getOrDefault(hero, ""); }

    public static Skill skillAt(String hero, int slotOneBased) {
        Skill[] arr = skillsOf(hero);
        if (arr == null) return null;
        int idx = SkillMath.slotIndex(slotOneBased);
        return idx >= 0 && idx < arr.length ? arr[idx] : null;
    }

    public static int totalSkills() {
        int n = 0;
        for (Skill[] arr : SKILLS.values()) n += arr.length;
        return n;
    }

    public static boolean exists(String skillId) {
        for (Skill[] arr : SKILLS.values()) {
            for (Skill s : arr) if (s.id.equals(skillId)) return true;
        }
        return false;
    }
}
