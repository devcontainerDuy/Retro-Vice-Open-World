package com.example.game

object MissionCatalog {
    val storyMissions: List<MissionDef> = listOf(
        MissionDef(
            id = 1,
            chapterTitle = "CHƯƠNG 1",
            title = "Chuyến Xe Hoàng Hôn",
            subtitle = "Lái xe đến Khách Sạn Vịnh 86 gặp Linh Chi nhận manh mối.",
            type = MissionType.REACH_POINT,
            rewardCash = 300,
            timeLimitSec = null,
            checkpoints = listOf(
                MissionCheckpoint(1020f, 1410f, "Khách Sạn Vịnh 86", radius = 84f),
            ),
            introDialogue = listOf(
                DialogueLine(
                    "Minh \"Mây\"",
                    PortraitId.MINH,
                    "Vịnh Hừng Đông năm 1986 vẫn rực rỡ mùi gió biển... nhưng phòng thu Hồng Đào của anh trai lại im bặt.",
                ),
                DialogueLine(
                    "Linh Chi",
                    PortraitId.LINH,
                    "Minh à, cuối cùng anh cũng về! Victor Lân vừa khóa cửa phòng thu. Hãy lái chiếc Flamingo GT qua Đại Lộ Hoàng Hôn gặp em nhé!",
                ),
            ),
            outroDialogue = listOf(
                DialogueLine(
                    "Linh Chi",
                    PortraitId.LINH,
                    "Anh tới nhanh thật! Victor đã lấy đi bản gốc băng cassette cuối cùng của anh trai anh — chúng ta cần hành động trước khi trời sáng.",
                ),
            ),
        ),
        MissionDef(
            id = 2,
            chapterTitle = "CHƯƠNG 2",
            title = "Giao Băng Trước Bão",
            subtitle = "Chuyển 3 gói băng tín hiệu qua Phố Cũ & Bến Cảng kịp giờ.",
            type = MissionType.TIMED_DELIVERY,
            rewardCash = 450,
            timeLimitSec = 85f,
            checkpoints = listOf(
                MissionCheckpoint(1560f, 2135f, "Ngã tư Chợ Cũ", radius = 82f),
                MissionCheckpoint(2360f, 1980f, "Cổng Cảng Bạc", radius = 82f),
                MissionCheckpoint(1980f, 1395f, "Quán Đĩa Than", radius = 82f),
            ),
            introDialogue = listOf(
                DialogueLine(
                    "Linh Chi",
                    PortraitId.LINH,
                    "Em đã sao lưu 3 tín hiệu phát sóng trên các cuộn băng phụ. Giao nhanh cho bạn bè ở Chợ Cũ và Cảng Bạc nhé!",
                ),
                DialogueLine(
                    "Minh \"Mây\"",
                    PortraitId.MINH,
                    "Cứ để anh lo. Bấm Turbo và ôm cua nhẹ nhàng thôi — thành phố này anh thuộc từng con hẻm.",
                ),
            ),
            outroDialogue = listOf(
                DialogueLine(
                    "Minh \"Mây\"",
                    PortraitId.MINH,
                    "Xong cả ba điểm! Tín hiệu đã kết nối, nhưng xe tải của Hội Sóng Đêm vừa rời Bãi Biển Ngọc.",
                ),
            ),
        ),
        MissionDef(
            id = 3,
            chapterTitle = "CHƯƠNG 3",
            title = "Đuổi Bắt Hội Sóng Đêm",
            subtitle = "Truy đuổi và huých nhẹ hoặc phát sóng âm chặn xe tải của Victor!",
            type = MissionType.INTERCEPT_RIVAL,
            rewardCash = 600,
            timeLimitSec = 100f,
            checkpoints = listOf(
                MissionCheckpoint(760f, 1020f, "Xe tải Sóng Đêm", radius = 85f),
            ),
            introDialogue = listOf(
                DialogueLine(
                    "Victor Lân",
                    PortraitId.VICTOR,
                    "Cậu em Minh đấy à? Đĩa nhạc của anh cậu giờ thuộc về Sóng Đêm rồi. Đuổi kịp xe tải của tôi rồi nói chuyện!",
                ),
                DialogueLine(
                    "Minh \"Mây\"",
                    PortraitId.MINH,
                    "Đừng mơ, Victor! Dùng Turbo áp sát hoặc Sóng Âm làm khựng chiếc Breeze Van đó lại!",
                ),
            ),
            outroDialogue = listOf(
                DialogueLine(
                    "Minh \"Mây\"",
                    PortraitId.MINH,
                    "Lấy lại được nửa đầu bản gốc rồi! Nhưng còi tuần tra bắt đầu hú sau lưng — phải cắt đuôi thôi!",
                ),
            ),
        ),
        MissionDef(
            id = 4,
            chapterTitle = "CHƯƠNG 4",
            title = "Cắt Đuôi Còi Hú",
            subtitle = "Lái xe đến Xưởng Xe Retro ở phía Đông để sơn lại & hạ truy nã.",
            type = MissionType.ESCAPE_AND_RESPRAY,
            rewardCash = 550,
            timeLimitSec = 90f,
            startWantStars = 2,
            checkpoints = listOf(
                MissionCheckpoint(1980f, 2460f, "Xưởng Xe Retro", radius = 92f),
            ),
            introDialogue = listOf(
                DialogueLine(
                    "Linh Chi",
                    PortraitId.LINH,
                    "Hội Sóng Đêm vừa báo nhầm biển số xe anh cho đội tuần tra! Phóng về Xưởng Xe Retro phía Đông Nam đổi màu xe gấp!",
                ),
            ),
            outroDialogue = listOf(
                DialogueLine(
                    "Minh \"Mây\"",
                    PortraitId.MINH,
                    "Màu sơn mới bóng loáng như xe vừa xuất xưởng! Không ai nhận ra chiếc xe cũ nữa.",
                ),
            ),
        ),
        MissionDef(
            id = 5,
            chapterTitle = "CHƯƠNG 5",
            title = "Hẹn Gặp Ở Cầu Tàu",
            subtitle = "Đón Linh Chi tại Bãi Biển Ngọc và đưa lên Biệt Thự Đồi Hoàng Hôn.",
            type = MissionType.ESCORT_RESCUE,
            rewardCash = 750,
            timeLimitSec = 105f,
            checkpoints = listOf(
                MissionCheckpoint(455f, 1820f, "Đón Linh Chi (Cầu tàu)", radius = 84f),
                MissionCheckpoint(1840f, 990f, "Biệt Thự Đồi Hoàng Hôn", radius = 90f),
            ),
            introDialogue = listOf(
                DialogueLine(
                    "Linh Chi",
                    PortraitId.LINH,
                    "Minh ơi! Em đang cầm mã mở Đài Phát Thanh ở cuối cầu tàu Bãi Biển Ngọc. Tới đón em lên Biệt Thự nhé!",
                ),
                DialogueLine(
                    "Minh \"Mây\"",
                    PortraitId.MINH,
                    "Anh tới ngay! Bấm chuyển góc nhìn 3D nghiêng hoặc 2D trên tùy thích để luồn qua khúc cua biển cho mượt.",
                ),
            ),
            outroDialogue = listOf(
                DialogueLine(
                    "Linh Chi",
                    PortraitId.LINH,
                    "An toàn rồi! Giờ chúng ta có đủ cả bản gốc lẫn mã sóng. Đêm nay cả Vịnh Hừng Đông sẽ nghe lại giai điệu thật!",
                ),
            ),
        ),
        MissionDef(
            id = 6,
            chapterTitle = "CHƯƠNG 6",
            title = "Đêm Phát Sóng Cuối",
            subtitle = "Kích hoạt 2 trạm tiếp sóng và chạm đỉnh Đài Phát Thanh FM!",
            type = MissionType.TOWER_FINALE,
            rewardCash = 1200,
            timeLimitSec = 130f,
            startWantStars = 3,
            checkpoints = listOf(
                MissionCheckpoint(1560f, 595f, "Trạm tiếp sóng Bắc", radius = 84f),
                MissionCheckpoint(2360f, 1395f, "Trạm tiếp sóng Đông", radius = 84f),
                MissionCheckpoint(2660f, 955f, "Đài Phát Thanh FM", radius = 94f),
            ),
            introDialogue = listOf(
                DialogueLine(
                    "Victor Lân",
                    PortraitId.VICTOR,
                    "Các người không thể kích hoạt đài FM đâu! Cả đội xe tuần tra sẽ chặn đứng mọi con đường lên đồi!",
                ),
                DialogueLine(
                    "Minh \"Mây\"",
                    PortraitId.MINH,
                    "Cứ chờ xem! Một vòng quanh Vịnh Hừng Đông, ba điểm sóng — và phòng thu Hồng Đào trở về tay chủ cũ!",
                ),
            ),
            outroDialogue = listOf(
                DialogueLine(
                    "Linh Chi",
                    PortraitId.LINH,
                    "Lên sóng rồi!! Bản nhạc cuối cùng của anh trai anh đang vang khắp Vịnh Hừng Đông!",
                ),
                DialogueLine(
                    "Victor \"Lão Bá\" Lân",
                    PortraitId.VICTOR,
                    "Đợi đã, Minh! Người đứng sau khóa phòng thu và sai xe tuần tra chặn cậu... chính là Đại Úy Khải!",
                ),
            ),
        ),
        MissionDef(
            id = 7,
            chapterTitle = "CHƯƠNG 7",
            title = "Sự Thật Sau Sóng Đêm",
            subtitle = "Gặp Lão Bá ở Cảng Bạc để lấy bằng chứng chống lại Đại Úy Khải.",
            type = MissionType.TIMED_DELIVERY,
            rewardCash = 950,
            timeLimitSec = 95f,
            startWantStars = 2,
            checkpoints = listOf(
                MissionCheckpoint(2420f, 2020f, "Kho Mật Cảng Bạc", radius = 84f),
                MissionCheckpoint(1560f, 1780f, "Bệnh Viện Vịnh 86", radius = 84f),
            ),
            introDialogue = listOf(
                DialogueLine(
                    "Victor \"Lão Bá\" Lân",
                    PortraitId.VICTOR,
                    "Tôi chỉ là con tốt! Đại Úy Khải giữ sổ đen trong Kho Cảng Bạc. Mau mang về cho Linh Chi trước khi hắn xóa dấu vết!",
                ),
                DialogueLine(
                    "Minh \"Mây\"",
                    PortraitId.MINH,
                    "Ra là vậy... Cả thành phố bị hắn thao túng từ sau tấm huy hiệu. Em sẽ đưa sự thật ra ánh sáng!",
                ),
            ),
            outroDialogue = listOf(
                DialogueLine(
                    "Linh Chi",
                    PortraitId.LINH,
                    "Đủ bằng chứng rồi! Nhưng Đại Úy Khải đã điều trực thăng và chặn đường lên Đồi Đài Phát Thanh!",
                ),
            ),
        ),
        MissionDef(
            id = 8,
            chapterTitle = "CHƯƠNG 8",
            title = "Bình Minh Trên Vịnh 86",
            subtitle = "Vượt vòng vây 4 sao, chặn xe chỉ huy của Đại Úy Khải & phát sóng sự thật!",
            type = MissionType.TOWER_FINALE,
            rewardCash = 1800,
            timeLimitSec = 140f,
            startWantStars = 4,
            checkpoints = listOf(
                MissionCheckpoint(1560f, 1395f, "Chốt Đại Lộ Hoàng Hôn", radius = 88f),
                MissionCheckpoint(2360f, 1395f, "Đường Lên Đồi Đông", radius = 88f),
                MissionCheckpoint(2660f, 955f, "Đỉnh Đài FM", radius = 98f),
            ),
            introDialogue = listOf(
                DialogueLine(
                    "Đại Úy Khải",
                    PortraitId.KHAI,
                    "Dừng xe lại, Minh \"Mây\"! Vịnh Hừng Đông này là địa bàn của tôi — mọi tín hiệu phải câm lặng!",
                ),
                DialogueLine(
                    "Minh \"Mây\"",
                    PortraitId.MINH,
                    "Không bao giờ! Bản cassette cuối cùng sẽ phát khắp thành phố ngay rạng sáng nay!",
                ),
            ),
            outroDialogue = listOf(
                DialogueLine(
                    "Linh Chi",
                    PortraitId.LINH,
                    "Thành công rồi Minh ơi! Toàn thành phố đang nghe lời thú tội của Khải xen lẫn bản nhạc mùa hè 1986!",
                ),
                DialogueLine(
                    "Minh \"Mây\"",
                    PortraitId.MINH,
                    "Bình minh lên rồi. Từ nay Vịnh Hừng Đông thực sự tự do — và truyền thuyết của phòng thu Hồng Đào sẽ sống mãi.",
                ),
            ),
        ),
    )

    val introActDialogue: List<DialogueLine> = listOf(
        DialogueLine(
            "Hồi 1 • Hoàng Hôn 1986",
            PortraitId.MINH,
            "Ba năm xa quê, Minh \"Mây\" trở về Vịnh Hừng Đông trên chiếc Flamingo GT hồng đào.",
        ),
        DialogueLine(
            "Hồi 2 • Tín Hiệu Đứt Đoạn",
            PortraitId.LINH,
            "Phòng thu Hồng Đào của anh trai Minh bị phong tỏa. Lão Bá và băng Rắn Đỏ chiếm giữ cả các tuyến phố biển.",
        ),
        DialogueLine(
            "Hồi 3 • Cuộn Băng Cuối",
            PortraitId.VICTOR,
            "Nhưng phía sau màn sương hoàng hôn vẫn còn một bàn tay giấu mặt lớn hơn... Cuộc đua bắt đầu ngay bây giờ!",
        ),
    )

    val characterProfiles: List<CharacterProfile> = listOf(
        CharacterProfile(
            name = "Minh \"Mây\"",
            role = "Tay lái & Nhân vật chính",
            bio = "Cựu tay đua đường biển trở về tìm lại bản thu cuối cùng của anh trai và giải thoát Vịnh Hừng Đông.",
            portrait = PortraitId.MINH,
            accent = androidx.compose.ui.graphics.Color(0xFFFF7F96),
        ),
        CharacterProfile(
            name = "Linh Chi",
            role = "Kỹ thuật viên Đài FM",
            bio = "Người bạn cũ giữ khóa sóng bí mật, luôn hỗ trợ Minh qua radio giữa mỗi nhiệm vụ.",
            portrait = PortraitId.LINH,
            accent = androidx.compose.ui.graphics.Color(0xFF6CE0CE),
        ),
        CharacterProfile(
            name = "Victor \"Lão Bá\" Lân",
            role = "Trùm Hội Sóng Đêm",
            bio = "Tưởng chừng là kẻ phản diện, nhưng về sau tiết lộ mình chỉ bị ép làm việc dưới trướng Đại Úy Khải.",
            portrait = PortraitId.VICTOR,
            accent = androidx.compose.ui.graphics.Color(0xFFFFE09E),
        ),
        CharacterProfile(
            name = "Đại Úy Khải",
            role = "Kẻ chủ mưu thật sự",
            bio = "Đứng sau đường dây tuần tra biến chất và âm mưu thâu tóm mọi trạm phát sóng Vịnh Hừng Đông.",
            portrait = PortraitId.KHAI,
            accent = androidx.compose.ui.graphics.Color(0xFFC09BFF),
        ),
    )

    val chronicleChapters: List<ChronicleChapter> = listOf(
        ChronicleChapter(
            "Chương I • Bóng Hoàng Hôn",
            "Minh trở lại, hội ngộ Linh Chi và lần theo 3 cuộn băng tín hiệu quanh Phố Cũ và Cảng Bạc (NV 01 – NV 03).",
        ),
        ChronicleChapter(
            "Chương II • Cơn Bão Sóng Đêm",
            "Cắt đuôi vòng vây cảnh sát, giải cứu Linh Chi ở cầu tàu và giành lại Đài FM từ tay Lão Bá (NV 04 – NV 06).",
        ),
        ChronicleChapter(
            "Chương III • Vạch Trần Đại Úy",
            "Sự thật chấn động lộ ra: Đại Úy Khải mới là chủ mưu. Minh phá chốt 4 sao và phát sóng sự thật lúc bình minh (NV 07 – NV 08).",
        ),
    )
}
