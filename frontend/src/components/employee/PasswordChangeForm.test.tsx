import { render, screen, fireEvent, cleanup } from "@testing-library/react";
import { describe, it, expect, vi, afterEach } from "vitest";
import { PasswordChangeForm } from "./PasswordChangeForm";

describe("PasswordChangeForm", () => {
  afterEach(() => {
    cleanup();
  });

  it("必須フィールドが表示される", () => {
    render(<PasswordChangeForm onSubmit={() => {}} />);

    expect(screen.getByLabelText("現在のパスワード")).toBeInTheDocument();
    expect(screen.getByLabelText("新しいパスワード")).toBeInTheDocument();
    expect(screen.getByLabelText("確認用パスワード")).toBeInTheDocument();
    expect(screen.getByRole("button", { name: "変更する" })).toBeInTheDocument();
  });

  it("確認用パスワードが一致しないとエラーが表示される", () => {
    render(<PasswordChangeForm onSubmit={() => {}} />);

    fireEvent.change(screen.getByLabelText("現在のパスワード"), {
      target: { value: "OldPassword123!" },
    });
    fireEvent.change(screen.getByLabelText("新しいパスワード"), {
      target: { value: "NewPassword456!" },
    });
    fireEvent.change(screen.getByLabelText("確認用パスワード"), {
      target: { value: "Different789!" },
    });
    fireEvent.click(screen.getByRole("button", { name: "変更する" }));

    expect(screen.getByText("新しいパスワードと確認用パスワードが一致しません")).toBeInTheDocument();
  });

  it("有効な入力で送信コールバックが呼ばれる", () => {
    const onSubmit = vi.fn();
    render(<PasswordChangeForm onSubmit={onSubmit} />);

    fireEvent.change(screen.getByLabelText("現在のパスワード"), {
      target: { value: "OldPassword123!" },
    });
    fireEvent.change(screen.getByLabelText("新しいパスワード"), {
      target: { value: "NewPassword456!" },
    });
    fireEvent.change(screen.getByLabelText("確認用パスワード"), {
      target: { value: "NewPassword456!" },
    });
    fireEvent.click(screen.getByRole("button", { name: "変更する" }));

    expect(onSubmit).toHaveBeenCalledWith("OldPassword123!", "NewPassword456!");
  });
});
