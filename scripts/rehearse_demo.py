from playwright.sync_api import sync_playwright, expect
import datetime as dt
import os
import sys
import time
from pathlib import Path
from icalendar import Calendar

base = (sys.argv[1] if len(sys.argv) > 1 else "http://localhost:8080").rstrip("/")
with sync_playwright() as a:
    browser = a.chromium.launch(channel=os.environ.get("PLAYWRIGHT_CHANNEL"))

    def login(account):
        p = browser.new_context(locale="vi-VN").new_page()
        p.goto(base + "/login")
        p.locator("[data-demo-user=" + account + "]").click()
        p.locator("form").get_by_role("button", name="Đăng nhập").click()
        p.goto(base + "/classes")
        return p

    s, t = login("student1"), login("tutor1")
    today = dt.datetime.strptime(
        s.locator(".class-heading p").inner_text().split(" · ")[0], "Ngày %d/%m/%Y"
    ).date()
    mark = time.monotonic()

    def tab(p, label):
        p.locator(".room-tabs a").filter(has_text=label).click()

    math_cards = s.get_by_role("link", name="Toán học · 2 thẻ đến hạn")
    math_room = math_cards.get_attribute("href").split("?", 1)[0]
    math_cards.click()
    question = s.locator(".recall-card h3").inner_text()
    s.get_by_text("Xem đáp án", exact=True).click()
    s.get_by_role("button", name="Đã nhớ").click()
    recalled = s.locator(".entry").filter(has_text=question)
    expect(recalled).to_contain_text((today + dt.timedelta(days=2)).strftime("%d/%m/%Y"))
    expect(recalled).to_contain_text("Sau 2 ngày")
    expect(s.get_by_text("1 thẻ đến hạn", exact=True)).to_be_visible()
    t.goto(base + math_room)
    tab(t, "Buổi học")
    day = today + dt.timedelta(days=2)
    title = "Luyện vẽ parabol"
    t.get_by_label("Nội dung buổi học").fill(title)
    t.locator("[name=start]").fill(str(day) + "T19:00")
    t.get_by_role("button", name="Thêm buổi học").click()
    expect(t.locator(".alert-danger")).to_contain_text("trùng giờ")
    expect(t.locator("[name=topic]")).to_have_value(title)
    t.locator("[name=start]").fill(str(day) + "T20:00")
    t.get_by_role("button", name="Thêm buổi học").click()
    lesson = t.locator(".entry").filter(has_text=title)
    with t.expect_download() as download:
        lesson.locator("a").click()
    event = Calendar.from_ical(Path(download.value.path()).read_bytes()).walk("VEVENT")[0]
    assert (
        event.decoded("DTSTART").hour == 13
        and event.decoded("DTEND").hour == 14
        and str(event["SUMMARY"]) == title
    )
    assert "Nguyễn Minh Anh" in str(event["DESCRIPTION"])
    tab(s, "Mục tiêu")
    s.get_by_role("button", name="Đánh dấu đạt").click()
    tab(s, "Nhật ký")
    s.locator("[name=topic]").fill("Vẽ parabol")
    s.locator("[name=minutes]").fill("30")
    s.get_by_role("button", name="Ghi vào nhật ký").click()
    s.get_by_role("link", name="Xem biểu đồ 7 ngày").click()
    expect(s.get_by_text("100 phút")).to_be_visible()
    expect(s.locator(".class-stats div").filter(has_text="Mục tiêu đạt được")).to_contain_text("2/2")
    tab(s, "Bài tập")
    s.locator("[name=answer]").fill("Đỉnh (2, −1), trục đối xứng x = 2")
    s.get_by_role("button", name="Lưu bài nộp").click()
    t.goto(base + "/classes")
    t.locator(".agenda-item").filter(has_text="Vẽ đồ thị").click()
    t.locator("[name=feedback]").fill("Đúng tọa độ đỉnh")
    t.get_by_role("button", name="Lưu nhận xét").click()
    s.reload()
    expect(s.get_by_text("Đúng tọa độ đỉnh", exact=True)).to_be_visible()
    tab(s, "Tin nhắn")
    s.locator("[name=body]").fill("Em nên luyện thêm bài nào?")
    s.get_by_role("button", name="Gửi tin nhắn").click()
    tab(t, "Tin nhắn")
    expect(t.get_by_text("Em nên luyện thêm bài nào?", exact=True)).to_be_visible()
    t.locator("[name=body]").fill("Em thử y = x² − 6x + 5 nhé")
    t.get_by_role("button", name="Gửi tin nhắn").click()
    s.bring_to_front()
    expect(s.get_by_text("Em thử y = x² − 6x + 5 nhé", exact=True)).to_be_visible(timeout=25000)
    expect(s.locator(".outgoing").filter(has_text="Em nên luyện thêm bài nào?")).to_contain_text(
        "Đã xem", timeout=25000
    )
    s.goto(base + "/classes")
    english_lesson = s.locator(".agenda-item").filter(has_text="Kể chuyện bằng thì quá khứ")
    english_schedule = english_lesson.get_attribute("href")
    english_lesson.click()
    s.get_by_role("button", name="Xác nhận đã học").click()
    tab(s, "Đánh giá")
    s.locator("[name=stars]").select_option("5")
    s.locator("[name=comment]").fill("Ví dụ phát âm dễ nhớ")
    s.get_by_role("button", name="Đăng đánh giá").click()
    s.goto(base + "/tutors")
    s.locator("#sort").select_option("rating")
    s.locator("form").get_by_role("button", name="Tìm gia sư", exact=True).click()
    expect(s.locator(".course").first).to_contain_text("Trần Quốc Bảo")
    s.locator(".course").first.get_by_role("button", name="Lưu gia sư").click()
    s.goto(base + "/student/saved")
    expect(s.get_by_text("1 đánh giá", exact=True)).to_be_visible()
    # Change the same vote to show the difference between raw and weighted ranking.
    s.goto(base + english_schedule)
    tab(s, "Đánh giá")
    s.locator("[name=stars]").select_option("1")
    s.get_by_role("button", name="Đăng đánh giá").click()
    s.goto(base + "/tutors?sort=rating")
    expect(s.locator(".course").first).to_contain_text("Trần Quốc Bảo")
    s.locator("#sort").select_option("weighted")
    s.locator("form").get_by_role("button", name="Tìm gia sư", exact=True).click()
    expect(s.locator(".course").last).to_contain_text("Trần Quốc Bảo")
    print(
        "Ten-feature two-session browser rehearsal passed; ICS event decoded; elapsed seconds",
        round(time.monotonic() - mark, 1),
    )
    browser.close()
